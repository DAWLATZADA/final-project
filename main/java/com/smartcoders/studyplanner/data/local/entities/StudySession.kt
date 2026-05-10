package com.smartcoders.studyplanner.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val taskId: Long,
    val subject: String,
    val startTime: Long,
    val durationMinutes: Int,
    val date: Long // date in millis (start of day)
)
