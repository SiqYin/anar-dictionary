#!/usr/bin/env python3
"""Resumable full-corpus English gloss translator for Anar Dictionary.

Calls ONLY Bilibili's open-source Index-Translate endpoint (`Index-Translate-2B`)
with zero external translation APIs. Stores checkpoints in SQLite WAL cache
(`scripts/.cache/en_gloss_cache.db`) so it can safely resume at any point.
"""

from __future__ import annotations

import json
import re
import sqlite3
import sys
import threading
import time
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

SCRIPT_DIR = Path(__file__).resolve().parent
CACHE_DIR = SCRIPT_DIR / ".cache"
SRC_DB_PATH = CACHE_DIR / "anar_dict.db"
OUT_DB_PATH = CACHE_DIR / "en_gloss_cache.db"

API_URL = "https://index-translate.bilibili.com/v1/chat/completions"
MODEL = "Index-Translate-2B"
BATCH_SIZE = 25
MAX_WORKERS = 12
RETRY_BATCH_SIZE = 10
REQUEST_TIMEOUT = 35

RE_THINK = re.compile(r"<think>[\s\S]*?</think>")
RE_NUM_LINE = re.compile(r"^\s*(\d+)[\.\)\-、:：]\s*(.+?)\s*$")
RE_CJK = re.compile(r"[\u4E00-\u9FFF\u3400-\u4DBF]")
RE_ARABIC = re.compile(r"[\u0600-\u06FF\uFB50-\uFEFF]")
RE_SPACES = re.compile(r"\s+")


def clean_en(raw: str) -> str:
    s = RE_THINK.sub("", raw)
    if "</think>" in s:
        s = s.rsplit("</think>", 1)[-1]
    s = s.strip().strip("\"'“”`").strip()
    s = s.rstrip(".。").strip()
    s = RE_SPACES.sub(" ", s)
    if not s or len(s) > 160:
        return ""
    if RE_CJK.search(s) or RE_ARABIC.search(s):
        return ""
    if s.startswith(("抱歉", "无法", "I cannot", "Sorry,")):
        return ""
    return s


def call_index_translate(items: list[str], attempt: int = 0) -> dict[int, str]:
    """Translate a numbered batch of Chinese headwords into English via Index-Translate-2B."""
    if len(items) == 1:
        prompt = f"请将以下文本翻译为英语，直接输出翻译结果，不要进行任何解释。\n\n{items[0]}"
    else:
        numbered = "\n".join(f"{i + 1}. {w}" for i, w in enumerate(items))
        prompt = "请将以下文本翻译为英语，直接输出翻译结果，不要进行任何解释。\n\n" + numbered

    payload = {
        "model": MODEL,
        "messages": [{"role": "user", "content": prompt}],
        "temperature": 0.0,
        "chat_template_kwargs": {"enable_thinking": False},
    }
    req = urllib.request.Request(
        API_URL,
        data=json.dumps(payload).encode("utf-8"),
        headers={
            "Content-Type": "application/json",
            "User-Agent": "Index-Translate-Client/1.0",
        },
    )
    try:
        with urllib.request.urlopen(req, timeout=REQUEST_TIMEOUT) as resp:
            data = json.loads(resp.read().decode("utf-8"))
        out = data["choices"][0]["message"]["content"]
    except urllib.error.HTTPError as e:
        raise RuntimeError(f"HTTP {e.code}") from e

    if len(items) == 1:
        c = clean_en(out)
        return {1: c} if c else {}

    out = RE_THINK.sub("", out)
    if "</think>" in out:
        out = out.rsplit("</think>", 1)[-1]

    parsed: dict[int, str] = {}
    for ln in out.splitlines():
        m = RE_NUM_LINE.match(ln)
        if not m:
            continue
        idx = int(m.group(1))
        if 1 <= idx <= len(items):
            c = clean_en(m.group(2))
            if c:
                parsed[idx] = c
    return parsed


def translate_batch_with_retries(batch: list[str]) -> tuple[dict[str, str], list[str], int]:
    """Returns (translated_map, missed_items, error_count)."""
    errors = 0
    for attempt, wait_s in enumerate((0, 2, 5, 10)):
        if wait_s:
            time.sleep(wait_s)
        try:
            res = call_index_translate(batch, attempt)
            mapped: dict[str, str] = {}
            missed: list[str] = []
            for i, w in enumerate(batch, 1):
                en = res.get(i, "")
                if en:
                    mapped[w] = en
                else:
                    missed.append(w)
            return mapped, missed, errors
        except Exception:
            errors += 1
    return {}, list(batch), errors


def init_cache_db() -> sqlite3.Connection:
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(str(OUT_DB_PATH), check_same_thread=False)
    conn.execute("PRAGMA journal_mode=WAL;")
    conn.execute("PRAGMA synchronous=NORMAL;")
    conn.execute(
        """
        CREATE TABLE IF NOT EXISTS zh_en (
            zh_sc TEXT PRIMARY KEY,
            en TEXT NOT NULL
        )
        """
    )
    conn.commit()
    return conn


def load_todo(out_conn: sqlite3.Connection) -> tuple[int, list[str]]:
    src = sqlite3.connect(str(SRC_DB_PATH))
    try:
        all_zh = [
            r[0]
            for r in src.execute(
                """
                SELECT zh_sc FROM (
                    SELECT zh_sc, MIN(rank_score) AS rs
                    FROM entries
                    GROUP BY zh_sc
                )
                ORDER BY rs ASC, length(zh_sc) ASC
                """
            ).fetchall()
            if r[0] and r[0].strip()
        ]
    finally:
        src.close()

    done = {
        r[0]
        for r in out_conn.execute("SELECT zh_sc FROM zh_en WHERE en != ''").fetchall()
    }
    todo = [w for w in all_zh if w not in done]
    return len(all_zh), todo


def run_pass(
    out_conn: sqlite3.Connection,
    items: list[str],
    batch_size: int,
    workers: int,
    total_all: int,
    already_done: int,
    label: str,
) -> list[str]:
    if not items:
        return []
    batches = [items[i : i + batch_size] for i in range(0, len(items), batch_size)]
    lock = threading.Lock()
    missed_all: list[str] = []
    done_in_pass = 0
    saved_in_pass = 0
    err_total = 0
    last_report = 0
    t0 = time.time()

    print(f"\n=== {label}: {len(items):,} items, batch={batch_size}, workers={workers} ({len(batches):,} batches) ===", flush=True)
    with ThreadPoolExecutor(max_workers=workers) as ex:
        futures = {ex.submit(translate_batch_with_retries, b): b for b in batches}
        for fut in as_completed(futures):
            mapped, missed, errs = fut.result()
            with lock:
                if mapped:
                    out_conn.executemany(
                        "INSERT OR REPLACE INTO zh_en (zh_sc, en) VALUES (?, ?)",
                        mapped.items(),
                    )
                    out_conn.commit()
                    saved_in_pass += len(mapped)
                missed_all.extend(missed)
                done_in_pass += len(mapped) + len(missed)
                err_total += errs

                if done_in_pass - last_report >= 2000 or done_in_pass == len(items):
                    last_report = done_in_pass
                    elapsed = max(0.001, time.time() - t0)
                    rate = done_in_pass / elapsed
                    rem = len(items) - done_in_pass
                    eta_min = rem / rate / 60 if rate > 0 else 0.0
                    cur_total = already_done + saved_in_pass
                    pct = cur_total / total_all * 100
                    print(
                        f"[{label}] {cur_total:,}/{total_all:,} ({pct:.2f}%) | "
                        f"pass_saved={saved_in_pass:,} missed={len(missed_all):,} errs={err_total} | "
                        f"rate={rate:.1f}/s | ETA={eta_min:.1f}m",
                        flush=True,
                    )
    return missed_all


def main() -> int:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    if not SRC_DB_PATH.exists():
        print(f"ERROR: Source DB not found: {SRC_DB_PATH}", flush=True)
        return 1

    out_conn = init_cache_db()
    total_all, todo = load_todo(out_conn)
    already_done = total_all - len(todo)
    print(f"Total distinct zh_sc: {total_all:,} | already cached: {already_done:,} | todo: {len(todo):,}", flush=True)

    # Pass 1: Main high-throughput pass (batch=25, workers=12)
    missed = run_pass(out_conn, todo, BATCH_SIZE, MAX_WORKERS, total_all, already_done, "PASS1")

    # Pass 2: Retry missed items with smaller batch=10, workers=8
    if missed:
        cur_done = out_conn.execute("SELECT COUNT(*) FROM zh_en WHERE en != ''").fetchone()[0]
        missed = run_pass(out_conn, missed, RETRY_BATCH_SIZE, 8, total_all, cur_done, "PASS2")

    # Pass 3: Stubborn singletons (batch=1, workers=6)
    if missed:
        cur_done = out_conn.execute("SELECT COUNT(*) FROM zh_en WHERE en != ''").fetchone()[0]
        # Cap pass 3 retry if huge; normally < 2,000 items
        missed = run_pass(out_conn, missed, 1, 6, total_all, cur_done, "PASS3")

    final_cnt = out_conn.execute("SELECT COUNT(*) FROM zh_en WHERE en != ''").fetchone()[0]
    pct = final_cnt / total_all * 100
    print(f"\n=== TRANSLATION COMPLETE: {final_cnt:,}/{total_all:,} ({pct:.2f}%) | remaining_missed={len(missed):,} ===", flush=True)
    for w in ("水", "石榴", "学校", "苹果", "天山", "白银", "知识", "硬币"):
        row = out_conn.execute("SELECT en FROM zh_en WHERE zh_sc=?", (w,)).fetchone()
        print(f"  {w} -> {row[0] if row else None}", flush=True)
    out_conn.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
