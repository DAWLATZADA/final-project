package com.smartcoders.studyplanner.data.remote

import retrofit2.http.Body
import retrofit2.http.POST

data class ScheduleRequest(
    val tasks: List<TaskInfo>,
    val availableHours: Int = 8,
    val preferredStartTime: String = "09:00"
)

data class TaskInfo(
    val id: Long,
    val title: String,
    val subject: String,
    val deadline: Long,
    val priority: Int,
    val estimatedMinutes: Int = 60
)

data class ScheduleResponse(
    val schedule: List<ScheduleBlock>
)

data class ScheduleBlock(
    val taskId: Long,
    val taskTitle: String,
    val subject: String,
    val startTime: String,
    val endTime: String,
    val durationMinutes: Int,
    val priority: Int
)

interface ApiService {

    @POST("api/generate-schedule")
    suspend fun generateSchedule(@Body request: ScheduleRequest): ScheduleResponse
}
