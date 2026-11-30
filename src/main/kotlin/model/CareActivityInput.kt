package model

import domain.enums.CaseCare
import java.time.LocalTime

data class CareActivityInput(
    val activityId: Int,
    val animalId: Int,
    val activityType: CaseCare,
    val durationMinutes: Int,
    val earliestStart: LocalTime,
    val latestEnd: LocalTime,
    val dependsOnActivityId: Int? = null
) {
    override fun toString(): String {
        return "${activityId.toString()} - ${activityType}"
    }
}
