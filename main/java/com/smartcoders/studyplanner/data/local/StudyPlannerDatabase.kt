package com.smartcoders.studyplanner.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.smartcoders.studyplanner.data.local.dao.StudySessionDao
import com.smartcoders.studyplanner.data.local.dao.SubjectDao
import com.smartcoders.studyplanner.data.local.dao.TaskDao
import com.smartcoders.studyplanner.data.local.entities.StudySession
import com.smartcoders.studyplanner.data.local.entities.Subject
import com.smartcoders.studyplanner.data.local.entities.Task

@Database(
    entities = [Task::class, Subject::class, StudySession::class],
    version = 1,
    exportSchema = false
)
abstract class StudyPlannerDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun subjectDao(): SubjectDao
    abstract fun studySessionDao(): StudySessionDao

    companion object {
        @Volatile
        private var INSTANCE: StudyPlannerDatabase? = null

        fun getDatabase(context: Context): StudyPlannerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyPlannerDatabase::class.java,
                    "study_planner_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
