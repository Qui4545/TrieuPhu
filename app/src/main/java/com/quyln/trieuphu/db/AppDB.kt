package com.quyln.trieuphu.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.quyln.trieuphu.db.dao.QuestionDAO
import com.quyln.trieuphu.db.entites.Question

@Database(entities = [Question::class], version = 1)
abstract class AppDB : RoomDatabase() {
    abstract fun dAO(): QuestionDAO?
}
