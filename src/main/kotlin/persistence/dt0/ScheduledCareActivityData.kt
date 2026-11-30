package persistence.dt0

import kotlinx.serialization.Serializable

@Serializable
data class ScheduledCareActivityData(
    val activityId: Int,
    val animalId: Int,
    val activityType: String,
    val durationMinutes: Int,
    val earliestStart: String,
    val latestEnd: String,
    val dependsOnActivityId: Int?,
    val startTime: String,
    val endTime: String,
    val staffIds: List<Int>,
    val facilityId: Int,
    val equipmentIds: List<Int>
)
