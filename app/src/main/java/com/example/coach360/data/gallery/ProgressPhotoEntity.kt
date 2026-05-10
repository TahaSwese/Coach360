package com.example.coach360.data.gallery

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress_photos")
data class ProgressPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val filePath: String, // Internal path to image
    val dateAdded: String,
    val timestamp: Long,   // For sorting
    val note: String = "",  // Optional: weight at that time
    val userId: String = ""
)