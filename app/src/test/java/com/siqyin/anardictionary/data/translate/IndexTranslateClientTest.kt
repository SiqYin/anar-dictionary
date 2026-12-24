package com.siqyin.anardictionary.data.translate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IndexTranslateClientTest {

    private val publicBase = "https://index-translate.bilibili.com/v1"
    private val customBase = "http://127.0.0.1:8000/v1"

    @Test
    fun buildModelCandidates_publicEndpoint_ordersFastAndFallback() {
        assertEquals(
            listOf(IndexTranslateClient.MODEL_2B, IndexTranslateClient.MODEL_9B),
            IndexTranslateClient.buildModelCandidates(IndexTranslateClient.MODEL_2B, publicBase),
        )
        assertEquals(
            listOf(IndexTranslateClient.MODEL_9B, IndexTranslateClient.MODEL_2B),
            IndexTranslateClient.buildModelCandidates(IndexTranslateClient.MODEL_9B, publicBase),
        )
        assertEquals(
            listOf(IndexTranslateClient.MODEL_35B, IndexTranslateClient.MODEL_2B),
            IndexTranslateClient.buildModelCandidates(IndexTranslateClient.MODEL_35B, publicBase),
        )
        assertEquals(
            listOf("Custom-Model", IndexTranslateClient.MODEL_2B),
            IndexTranslateClient.buildModelCandidates("Custom-Model", publicBase),
        )
        assertEquals(
            listOf(IndexTranslateClient.MODEL_2B, IndexTranslateClient.MODEL_9B),
            IndexTranslateClient.buildModelCandidates("   ", publicBase),
        )
    }

    @Test
    fun buildModelCandidates_customEndpoint_keepsSingleModel() {
        assertEquals(
            listOf(IndexTranslateClient.MODEL_35B),
            IndexTranslateClient.buildModelCandidates(IndexTranslateClient.MODEL_35B, customBase),
        )
        assertEquals(
            listOf("my-local-model"),
            IndexTranslateClient.buildModelCandidates("my-local-model", customBase),
        )
    }

    @Test
    fun formatHttpError_stripsHtmlAndExtractsTitle() {
        val rawHtml = """
            <html>
            <head><title>504 Gateway Time-out</title></head>
            <body>
            <center><h1>504 Gateway Time-out</h1></center>
            <hr><center>openresty</center>
            </body>
            </html>
        """.trimIndent()
        val formatted = IndexTranslateClient.formatHttpError(504, rawHtml)
        assertEquals("HTTP 504: 504 Gateway Time-out", formatted)
        assertFalse(formatted.contains("<"))
        assertFalse(formatted.contains(">"))
    }

    @Test
    fun formatHttpError_handlesJsonAndBlankBodies() {
        assertEquals(
            "HTTP 503: model overloaded",
            IndexTranslateClient.formatHttpError(503, """{"error":{"message":"model overloaded"}}"""),
        )
        assertEquals("HTTP 504", IndexTranslateClient.formatHttpError(504, "   "))
    }

    @Test
    fun shouldRetryWithFallback_matchesTransientCodesOnly() {
        for (code in listOf(404, 408, 429, 500, 502, 503, 504)) {
            assertTrue("Expected retry for HTTP $code", IndexTranslateClient.shouldRetryWithFallback(code))
        }
        for (code in listOf(400, 401, 403)) {
            assertFalse("Expected no retry for HTTP $code", IndexTranslateClient.shouldRetryWithFallback(code))
        }
    }

    @Test
    fun prepareUyghurInput_autoDetectsTraditionalAndLatin() {
        val arabic = "ياخشىمۇسىز"
        assertEquals(arabic, IndexTranslateClient.prepareUyghurInput(arabic))
        assertEquals("ئانار", IndexTranslateClient.prepareUyghurInput("anar"))
        assertEquals("ياخشىمۇسىز", IndexTranslateClient.prepareUyghurInput("yaxshimusiz"))
    }
}
