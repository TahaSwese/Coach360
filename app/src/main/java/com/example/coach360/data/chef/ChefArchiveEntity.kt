package com.example.coach360.data.chef

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chef_archives")
data class ChefArchiveEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val content: String,
    val dateSaved: String
)