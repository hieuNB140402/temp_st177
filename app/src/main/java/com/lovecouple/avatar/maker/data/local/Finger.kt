package com.lovecouple.avatar.maker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "finger")
data class Finger(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val category: String = "",
    val path: String = "",
    val thumbnail: String = "",
    val type: String = "",
    var isFavorite: Boolean = false
)
