package com.smartcoders.studyplanner.data.repository

import com.smartcoders.studyplanner.data.local.dao.StudySessionDao
import com.smartcoders.studyplanner.data.local.dao.SubjectDao
import com.smartcoders.studyplanner.data.local.dao.TaskDao
import com.smartcoders.studyplanner.data.local.entities.StudySession
import com.smartcoders.studyplanner.data.local.entities.Subject
import com.smartcoders.studyplanner.data.local.entities.Task
import com.smartcoders.studyplanner.data.remote.RetrofitClient
import com.smartcoders.studyplanner.data.remote.ScheduleBlock
import com.smartcoders.studyplanner.data.remote.ScheduleRequest
import com.smartcoders.studyplanner.data.remote.TaskInfo
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StudyRepository(
    private val taskDao: TaskDao,
    private val subjectDao: SubjectDao,
    private val studySessionDao: StudySessionDao
) {
    // Task operations
    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()
    fun getPendingTasks(): Flow<List<Task>> = taskDao.getPendingTasks()
    fun getCompletedTasks(): Flow<List<Task>> = taskDao.getCompletedTasks()
    suspend fun getTaskById(id: Long): Task? = taskDao.getTaskById(id)
    suspend fun insertTask(task: Task): Long = taskDao.insertTask(task)
    suspend fun updateTask(task: Task) = taskDao.updateTask(task)
    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)
    suspend fun setTaskCompleted(taskId: Long, completed: Boolean) =
        taskDao.setTaskCompleted(taskId, completed)
    fun getTotalTaskCount(): Flow<Int> = taskDao.getTotalTaskCount()
    fun getCompletedTaskCount(): Flow<Int> = taskDao.getCompletedTaskCount()

    fun getTasksForToday(): Flow<List<Task>> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis
        return taskDao.getTasksForDate(startOfDay, endOfDay)
    }

    // Subject operations
    fun getAllSubjects(): Flow<List<Subject>> = subjectDao.getAllSubjects()
    suspend fun insertSubject(subject: Subject): Long = subjectDao.insertSubject(subject)
    suspend fun deleteSubject(subject: Subject) = subjectDao.deleteSubject(subject)

    // Study session operations
    fun getAllSessions(): Flow<List<StudySession>> = studySessionDao.getAllSessions()
    fun getTotalStudyMinutes(): Flow<Int?> = studySessionDao.getTotalStudyMinutes()
    suspend fun insertSession(session: StudySession): Long =
        studySessionDao.insertSession(session)

    // AI Schedule generation
    suspend fun generateAISchedule(tasks: List<Task>): List<ScheduleBlock> {
        return try {
            val taskInfoList = tasks.map { task ->
                TaskInfo(
                    id = task.id,
                    title = task.title,
                    subject = task.subject,
                    deadline = task.deadline,
                    priority = task.priority
                )
            }
            val request = ScheduleRequest(tasks = taskInfoList)
            val response = RetrofitClient.apiService.generateSchedule(request)
            response.schedule
        } catch (e: Exception) {
            // Fallback: generate schedule locally
            generateLocalSchedule(tasks)
        }
    }

    private fun generateLocalSchedule(tasks: List<Task>): List<ScheduleBlock> {
        val sortedTasks = tasks
            .filter { !it.isCompleted }
            .sortedWith(compareByDescending<Task> { it.priority }.thenBy { it.deadline })

        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 9)
        calendar.set(Calendar.MINUTE, 0)

        return sortedTasks.mapIndexed { index, task ->
            val startTime = timeFormat.format(calendar.time)
            val duration = when (task.priority) {
                3 -> 90 // High priority: 90 min
                2 -> 60 // Medium priority: 60 min
                else -> 45 // Low priority: 45 min
            }
            calendar.add(Calendar.MINUTE, duration)
            val endTime = timeFormat.format(calendar.time)
            calendar.add(Calendar.MINUTE, 15) // 15 min break

            ScheduleBlock(
                taskId = task.id,
                taskTitle = task.title,
                subject = task.subject,
                startTime = startTime,
                endTime = endTime,
                durationMinutes = duration,
                priority = task.priority
            )
        }
    }
}
