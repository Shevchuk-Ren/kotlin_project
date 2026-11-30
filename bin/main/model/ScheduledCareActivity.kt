package model

import domain.enums.CaseCare
import java.time.LocalTime

data class ScheduledCareActivity(
    val activityId: Int,
    val animalId: Int,
    val activityType: CaseCare,
    val durationMinutes: Int,
    val earliestStart: LocalTime,
    val latestEnd: LocalTime,
    val dependsOnActivityId: Int?,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val staffIds: List<Int>,
    val facilityId: Int,
    val equipmentIds: List<Int>
)
