package com.smartcoders.studyplanner.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smartcoders.studyplanner.StudyPlannerApp

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val taskTitle = inputData.getString(KEY_TASK_TITLE) ?: return Result.failure()
        val taskId = inputData.getLong(KEY_TASK_ID, -1)
        if (taskId == -1L) return Result.failure()

        NotificationHelper.showTaskReminder(applicationContext, taskTitle, taskId)
        return Result.success()
    }

    companion object {
        const val KEY_TASK_TITLE = "task_title"
        const val KEY_TASK_ID = "task_id"
    }
}
