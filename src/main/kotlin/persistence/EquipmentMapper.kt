package persistence


import domain.Equipment
import persistence.dt0.EquipmentData


fun Equipment.toData(): EquipmentData {
    return EquipmentData(

    )
}

fun EquipmentData.toDomain(): Equipment {
    return Equipment(

    )
}