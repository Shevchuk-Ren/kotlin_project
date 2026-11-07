package service

import domain.Animal
import domain.enums.AnimalSex
import domain.enums.AnimalStatus
import domain.enums.Animals
import repository.AnimalRepository

class AnimalService(private val repository: AnimalRepository) {
    fun createAnimal(
        caseId: Int,
        species: Animals, 
        sex: AnimalSex, 
        condition: AnimalStatus, 
        rehabitationCaseId: Int?
    ): Animal {
        
        val addAnimal = Animal(
            caseId = caseId,
            species = species,
            sex = sex,
            condition = condition, 
            rehabitationCaseId = rehabitationCaseId
        )


        repository.save(addAnimal)

        return addAnimal
    }

    fun getAllAnimals(): List<Animal> {
        return repository.findAll()
    }
    fun getById(id: Int): Animal? {
        return repository.findById(id)
    }
    fun deleteById(id: Int): Boolean {
        return repository.delete(id)
    }
    fun update(
        animalId: Int,
        caseId: Int,
        species: Animals, 
        sex: AnimalSex, 
        condition: AnimalStatus, 
        rehabitationCaseId: Int?): Animal {
            val editAnimal = repository.findById(animalId) ?: throw IllegalArgumentException("Equipment $animalId not found")

            editAnimal.updateDetails(
                newCaseId = caseId,
                newSpecies = species,
                newSex = sex,
                newCondition = condition, 
                newRehabitationCaseId = rehabitationCaseId

            )
            repository.save(editAnimal)
            return editAnimal
        } 
}