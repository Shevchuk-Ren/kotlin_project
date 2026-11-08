package persistence.dto

import domain.enums.AnimalSex
import domain.enums.AnimalStatus
import domain.enums.Animals

data class AnimalData(
    val animalId: Int,
    val caseId: Int,
    val species: Animals,
    val sex: AnimalSex,
    val condition: AnimalStatus,
)
