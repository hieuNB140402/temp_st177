package com.lovecouple.avatar.maker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface FingerDAO {
    @Insert
    suspend fun insertFinger(finger: Finger)

    @Query("SELECT * FROM finger")
    suspend fun getAllFinger() : List<Finger>

    @Query("SELECT * FROM finger WHERE isFavorite = 1")
    suspend fun getFingerByFavorite(): List<Finger>

    @Query("SELECT * FROM finger WHERE path = :path LIMIT 1")
    suspend fun getFingerByPath(path: String): Finger?

    @Query("SELECT * FROM finger WHERE category = :category")
    suspend fun getFingerListByCategory(category: String): List<Finger>

    @Query("SELECT * FROM finger WHERE id = :id")
    suspend fun selectFingerById(id: Int) : Finger

    @Update
    suspend fun updateFinger(finger: Finger)

    @Query("UPDATE finger SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteById(id: Int, isFavorite: Boolean)

    @Transaction
    suspend fun upsertFinger(finger: Finger) {
        val existing = getFingerByPath(finger.path)
        if (existing == null) {
            insertFinger(finger)
        } else {
            val updated = finger.copy(id = existing.id, isFavorite = existing.isFavorite)
            updateFinger(updated)
        }
    }
}