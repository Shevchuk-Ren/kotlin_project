package persistence


import domain.Equipment
import domain.enums.Availability
import domain.enums.EquipmentType
import domain.enums.Locations
import persistence.dt0.EquipmentData


fun Equipment.toData(): EquipmentData {
    return EquipmentData(
        equipmentId = equipmentId,
        type = type.name,
        location = location.name,
        quantity = quantity,
        availability = availability.name,
    )
}

fun EquipmentData.toDomain(): Equipment {
    return Equipment(
        type = EquipmentType.valueOf(type),
        location = Locations.valueOf(location),
        quantity = quantity,
        availability = Availability.valueOf(availability),
        equipmentId = equipmentId,
    )
}