package com.quyln.trieuphu.model

import android.app.Application
import androidx.room.Room
import com.quyln.trieuphu.db.AppDB
import com.quyln.trieuphu.repository.CommonUtils
import com.quyln.trieuphu.viewmodel.MainViewModel

class App : Application() {
   lateinit var storage: Storage
        private set
    lateinit var db: AppDB
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        MainViewModel.time = CommonUtils.instance!!.getQuestionTime()
        storage = Storage()
        db = Room.databaseBuilder(
            applicationContext,
            AppDB::class.java,
            "Question"
        )
            .createFromAsset("db/Question")
            .build()
    }

    companion object {
       lateinit var instance: App
            private set
    }
}