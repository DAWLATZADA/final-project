package com.smartcoders.studyplanner.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val subject: String,
    val deadline: Long, // timestamp in millis
    val priority: Int = 1, // 1=Low, 2=Medium, 3=High
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
