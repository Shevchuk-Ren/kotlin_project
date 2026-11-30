package persistence.dt0

import kotlinx.serialization.Serializable

@Serializable
data class CarePlanData(
    val planId: Int,
    val date: String,
    val activities: List<ScheduledCareActivityData>
)
