package persistence.dto

import domain.enums.Availability
import domain.enums.EquipmentType
import domain.enums.Locations

data class EquipmentData(
    val equipmentId: Int,
    val type: EquipmentType,
    val location: Locations,
    val quantity: Int,
    val availability: Availability
)
