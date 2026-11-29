package persistence.dt0

import kotlinx.serialization.Serializable

@Serializable
data class CareResourcesData(
    val rehabId: Int,
    val animalId: Int,
    val requirements: Set<String>,
    val rehabilitationCase: String? = "",
    val staffSkills: Set<String>? = emptySet(),
    val equipment: Set<String>? = emptySet(),
    val features: Set<String>? = emptySet(),
    val facilityType: String? = null,
    val status: String,
    val assignedFacility: Int? = null
)
