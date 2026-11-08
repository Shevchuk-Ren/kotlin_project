package persistence.dto

import domain.enums.Availability
import kotlinx.serialization.Serializable

@Serializable
data class EquipmentData(
    val equipmentId: Int,
    val type: String,
    val location: String,
    val quantity: Int,
    val availability: Availability
)
