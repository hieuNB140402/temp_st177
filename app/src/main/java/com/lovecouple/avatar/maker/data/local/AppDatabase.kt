package com.lovecouple.avatar.maker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
@Database(entities = [Finger::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase(){
    abstract fun fingerDAO(): FingerDAO

}