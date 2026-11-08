package persistence.dto

import kotlinx.serialization.Serializable

@Serializable
data class FacilityData(
    val facilityId: Int,
    val name: String,
    val location: String,
    val capacity: Int,
    val suitableSpecies: Set<String>,
    val types: String,
    val features: Set<String>,
    val availability: String
)
