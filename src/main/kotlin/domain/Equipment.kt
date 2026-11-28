package domain

import domain.enums.Availability
import domain.enums.EquipmentType
import domain.enums.Locations


class Equipment(
    type: EquipmentType,
    location: Locations,
    quantity: Int,
    availability: Availability,
    val equipmentId: Int = nextEquipmentId++
) {

    var type: EquipmentType = type
        private set
    var location: Locations = location
        private set
    var quantity: Int = quantity
        private set
    var availability: Availability = availability
        private set

    // private val availableLocations = locations.toMutableMap()

    init {
        require(quantity >= 0) {
            "Quantity must be greater than -1"
        }
    }

    companion object {
        private var nextEquipmentId = 1

        fun restoreNextId(lastId: Int) {
            nextEquipmentId = maxOf(lastId, nextEquipmentId, lastId + 1)
        }
    }

    fun updateDetails(
        newType: EquipmentType,
        newLocation: Locations,
        newQuantity: Int,
        newAvailability: Availability
    ) {
        require(newQuantity >= 0) {
            "Quantity must be greater than -1"
        }
        type = newType
        location = newLocation
        quantity = newQuantity
        availability = newAvailability
    }
    // fun getAvailableLocations(): Set<String> =
    //     availableLocations.filterValues {it > 0}.keys

    // fun getQuantity(location: String): Int {
    //     return availableLocations[location] ?: 0
    // }

    // fun getTotalQuantity(): Int {
    //     return availableLocations.values.sum()
    // }
    // fun isAvailableLocation(location: String): Boolean {
    //     return (availableLocations[location] ?: 0) > 0
    // }
}