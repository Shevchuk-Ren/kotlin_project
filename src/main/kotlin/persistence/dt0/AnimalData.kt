package persistence.dt0

import kotlinx.serialization.Serializable

@Serializable
data class AnimalData(
    val animalId: Int,
    val caseId: Int,
    val species: String,
    val sex: String,
    val condition: String,
)
