package domain

import domain.enums.*

class Facility(
    name: String,
    location: Locations,
    capacity: Int,
    suitableSpecies: Set<Animals>,
    types: FacilityType,
    features: Set<FacilityFeature>,
    availability: Availability,
    val facilityId: Int = nextFacilityId++
) {


    var name: String = name
        private set

    var location: Locations = location
        private set

    var capacity: Int = capacity
        private set
    var types: FacilityType = types
        private set
    var availability: Availability = availability
        private set
    var suitableSpecies: Set<Animals> = suitableSpecies
        private set
    var features: Set<FacilityFeature> = features
        private set

    companion object {
        private var nextFacilityId = 1

        fun restoreNextId(lastId: Int) {
            nextFacilityId = maxOf(lastId, nextFacilityId, lastId + 1)
        }
    }

    init {
        require(name.isNotBlank()) {
            "Name can't be empty"
        }

        require(suitableSpecies.isNotEmpty()) {
            "Species can't be empty"
        }
        require(features.isNotEmpty()) {
            "Facilities can't be empty"
        }
    }

    fun updateLocation(updatedLoc: Locations) {
        location = updatedLoc
    }

    fun updateCapacity(updatedCapacity: Int) {
        capacity = updatedCapacity
    }

    fun updateDetails(
        newName: String,
        newLocation: Locations,
        newCapacity: Int,
        newSuitableSpecies: Set<Animals>,
        newTypes: FacilityType,
        newFeatures: Set<FacilityFeature>,
        newAvailability: Availability
    ) {
        require(newCapacity >= 0) {
            "Quantity must be greater than -1"
        }
        require(newSuitableSpecies.isNotEmpty()) {
            "Species can't be empty"
        }
        require(newFeatures.isNotEmpty()) {
            "Facilities can't be empty"
        }
        require(newName.isNotBlank()) {
            "Name can't be empty"
        }

        name = newName
        types = newTypes
        location = newLocation
        capacity = newCapacity
        suitableSpecies = newSuitableSpecies
        features = newFeatures
        availability = newAvailability
    }

    fun checkAvailability(): Boolean {
        return availability == Availability.AVAILABLE
    }

    // species
//    fun addSpecies(species: String) {
//        setOfSpecies.add(species)
//    }
//
//    fun deleteSpecies(species: String) {
//        setOfSpecies.remove(species)
//    }
//
//    fun checkSpecies(species: String): Boolean {
//        return species in setOfSpecies
//    }
//
//    fun getAllspecies(): Set<String> {
//        return setOfSpecies.toSet()
//    }
//
//    // facilities
//    fun addFacility(facility: String) {
//        setOfFacilities.add(facility)
//    }
//
//    fun deleteFacility(facility: String) {
//        setOfFacilities.remove(facility)
//    }
//
//    fun checkFacility(facility: String): Boolean {
//        return facility in setOfFacilities
//    }
//
//    fun getAllFacilities(): Set<String> {
//        return setOfFacilities.toSet()
//    }
}