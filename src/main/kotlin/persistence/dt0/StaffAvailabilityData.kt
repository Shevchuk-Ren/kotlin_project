package persistence.dt0

import kotlinx.serialization.Serializable

@Serializable
data class StaffAvailabilityData(
    val availabilityId: Int,
    val staffId: Int,
    val date: String,
    val startTime: String,
    val endTime: String
)
