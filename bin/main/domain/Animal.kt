package domain

import domain.enums.AnimalSex
import domain.enums.AnimalStatus
import domain.enums.Animals

class Animal(
    caseId: Int,
    species: Animals,
    sex: AnimalSex,
    condition: AnimalStatus,
    val animalId: Int = nextAnimalId++
) {

    var caseId: Int = caseId
        private set
    var species: Animals = species
        private set
    var sex: AnimalSex = sex
        private set

    var condition: AnimalStatus = condition
        private set

    companion object {
        private var nextAnimalId = 1

        fun restoreNextId(lastId: Int) {
            nextAnimalId = maxOf(lastId, nextAnimalId, lastId + 1)
        }
    }

    fun updateCondition(changeCond: AnimalStatus) {
        condition = changeCond
    }

    fun updateDetails(
        newCaseId: Int,
        newSpecies: Animals,
        newSex: AnimalSex,
        newCondition: AnimalStatus
    ) {
        caseId = newCaseId
        species = newSpecies
        sex = newSex
        condition = newCondition
    }

}