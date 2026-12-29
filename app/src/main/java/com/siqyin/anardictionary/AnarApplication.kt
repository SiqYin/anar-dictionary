package com.siqyin.anardictionary

import android.app.Application
import com.siqyin.anardictionary.core.tts.AnarSpeechController
import com.siqyin.anardictionary.core.tts.UyghurOnnxTtsEngine
import com.siqyin.anardictionary.core.tts.UyghurTtsModelManager
import com.siqyin.anardictionary.data.prefs.UserPreferencesRepository
import com.siqyin.anardictionary.data.repository.DictionaryRepository
import com.siqyin.anardictionary.data.translate.IndexTranslateClient
import com.siqyin.anardictionary.data.update.AppUpdateChecker

class AnarApplication : Application() {

    lateinit var dictionaryRepository: DictionaryRepository
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    lateinit var translateClient: IndexTranslateClient
        private set

    lateinit var appUpdateChecker: AppUpdateChecker
        private set

    lateinit var ttsEngine: UyghurOnnxTtsEngine
        private set

    lateinit var ttsModelManager: UyghurTtsModelManager
        private set

    lateinit var speechController: AnarSpeechController
        private set

    override fun onCreate() {
        super.onCreate()
        dictionaryRepository = DictionaryRepository(this)
        preferencesRepository = UserPreferencesRepository(this)
        translateClient = IndexTranslateClient(
            chineseConverter = { runCatching { dictionaryRepository.getChineseConverter() }.getOrNull() }
        )
        appUpdateChecker = AppUpdateChecker()
        ttsEngine = UyghurOnnxTtsEngine(this)
        ttsModelManager = UyghurTtsModelManager(this, ttsEngine)
        speechController = AnarSpeechController(this, ttsModelManager, ttsEngine)
    }
}
