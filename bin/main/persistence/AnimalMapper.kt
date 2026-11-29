package persistence

import domain.Animal
import domain.enums.AnimalSex
import domain.enums.AnimalStatus
import domain.enums.Animals
import persistence.dt0.AnimalData


fun Animal.toData(): AnimalData {
    return AnimalData(
        animalId = animalId,
        caseId = caseId,
        species = species.name,
        sex = sex.name,
        condition = condition.name,
    )
}

fun AnimalData.toDomain(): Animal {
    return Animal(
        caseId = caseId,
        species = Animals.valueOf(species),
        sex = AnimalSex.valueOf(sex),
        condition = AnimalStatus.valueOf(condition),
        animalId = animalId
    )
}