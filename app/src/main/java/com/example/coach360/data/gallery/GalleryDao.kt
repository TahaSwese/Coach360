package com.example.coach360.data.gallery

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GalleryDao {
    @Insert
    suspend fun insertPhoto(photo: ProgressPhotoEntity)

    @Delete
    suspend fun deletePhoto(photo: ProgressPhotoEntity)

    @Query("SELECT * FROM progress_photos WHERE userId = :uid ORDER BY timestamp DESC")
    fun getUserPhotos(uid: String): Flow<List<ProgressPhotoEntity>>

    @Query("SELECT COUNT(*) FROM progress_photos WHERE userId = :uid")
    suspend fun getUserPhotoCount(uid: String): Int
}