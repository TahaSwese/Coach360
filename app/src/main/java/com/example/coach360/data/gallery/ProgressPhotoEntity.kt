package com.example.coach360.data.gallery

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val filePath: String, // Internal path to image
    val dateAdded: String, // ISO Date "2023-12-01"
    val timestamp: Long,   // For sorting
    val note: String = ""  // Optional: weight at that time
)