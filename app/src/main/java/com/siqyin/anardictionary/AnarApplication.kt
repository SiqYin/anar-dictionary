package com.siqyin.anardictionary

import android.app.Application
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

    override fun onCreate() {
        super.onCreate()
        dictionaryRepository = DictionaryRepository(this)
        preferencesRepository = UserPreferencesRepository(this)
        translateClient = IndexTranslateClient(
            chineseConverter = { runCatching { dictionaryRepository.getChineseConverter() }.getOrNull() }
        )
        appUpdateChecker = AppUpdateChecker()
    }
}
