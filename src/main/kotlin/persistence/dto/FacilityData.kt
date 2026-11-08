package persistence.dto

import domain.enums.*

data class FacilityData(
    val facilityId: Int,
    val name: String,
    val location: Locations,
    val capacity: Int,
    val suitableSpecies: Set<Animals>,
    val types: FacilityType,
    val features: Set<FacilityFeature>,
    val availability: Availability
)
