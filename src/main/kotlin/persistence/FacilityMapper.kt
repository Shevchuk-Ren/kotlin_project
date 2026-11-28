package persistence

import domain.Facility
import domain.enums.*
import persistence.dt0.FacilityData


fun Facility.toData(): FacilityData {
    return FacilityData(
        facilityId = facilityId,
        name = name,
        location = location.name,
        capacity = capacity,
        suitableSpecies = suitableSpecies.map { it.name }.toSet(),
        types = types.name,
        features = features.map { it.name }.toSet(),
        availability = availability.name
    )
}

fun FacilityData.toDomain(): Facility {
    return Facility(
        name = name,
        location = Locations.valueOf(location),
        capacity = capacity,
        suitableSpecies = suitableSpecies.map { Animals.valueOf(it) }.toSet(),
        types = FacilityType.valueOf(types),
        features = features.map { FacilityFeature.valueOf(it) }.toSet(),
        availability = Availability.valueOf(availability),
        facilityId = facilityId
    )
}