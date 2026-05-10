package com.smartcoders.studyplanner

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import com.smartcoders.studyplanner.data.local.StudyPlannerDatabase
import com.smartcoders.studyplanner.data.repository.StudyRepository

class StudyPlannerApp : Application() {

    val database by lazy { StudyPlannerDatabase.getDatabase(this) }
    val repository by lazy {
        StudyRepository(
            database.taskDao(),
            database.subjectDao(),
            database.studySessionDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Study Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminders for study tasks and deadlines"
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "study_reminders"
    }
}
