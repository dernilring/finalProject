package com.example.finalproject.data

import android.graphics.Bitmap
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "look")
data class LookEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val image: Bitmap?,
    val name: String?,
    val savedAt: Long = System.currentTimeMillis()
)
