package domain

import model.ScheduledCareActivity
import java.time.LocalDate

class CarePlan(
    val date: LocalDate,
    activities: List<ScheduledCareActivity>,
    val planId: Int = nextPlanId++
) {
    var activities: List<ScheduledCareActivity> = activities
        private set

    companion object {
        private var nextPlanId = 1

        fun restoreNextId(lastId: Int) {
            nextPlanId = maxOf(lastId, nextPlanId, lastId + 1)
        }
    }

    fun updateDetails(
        newActivities: List<ScheduledCareActivity>
    ) {
        activities = newActivities
    }
}