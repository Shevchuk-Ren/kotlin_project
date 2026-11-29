package service

import domain.Facility
import domain.enums.*
import repository.FacilityRepository

class FacilityService(private val repository: FacilityRepository) {
    fun create(
        name: String,
        location: Locations,
        capacity: Int,
        suitableSpecies: Set<Animals>,
        types: FacilityType,
        features: Set<FacilityFeature>,
        availability: Availability
    ): Facility {

        val addFacility = Facility(
            name = name.trim(),
            types = types,
            location = location,
            capacity = capacity,
            suitableSpecies = suitableSpecies,
            features = features,
            availability = availability
        )


        repository.save(addFacility)

        return addFacility
    }

    fun getAllItems(): List<Facility> {
        return repository.findAll()
    }

    fun getById(id: Int): Facility? {
        return repository.findById(id)
    }

    fun deleteById(id: Int): Boolean {
        return repository.delete(id)
    }

    fun update(
        facilityId: Int,
        name: String,
        location: Locations,
        capacity: Int,
        suitableSpecies: Set<Animals>,
        types: FacilityType,
        features: Set<FacilityFeature>,
        availability: Availability
    ): Facility {

        val newFacility =
            repository.findById(facilityId) ?: throw IllegalArgumentException("Facility $facilityId not found")

        newFacility.updateDetails(
            newName = name,
            newLocation = location,
            newCapacity = capacity,
            newSuitableSpecies = suitableSpecies,
            newTypes = types,
            newFeatures = features,
            newAvailability = availability

        )
        repository.save(newFacility)

        return newFacility
    }
    
    

}