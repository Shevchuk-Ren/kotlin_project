package repository

import domain.Animal

class AnimalRepository {
    private val animals = mutableMapOf<Int, Animal>()
    
    fun save(animal: Animal) {
        animals[animal.animalId] = animal
    }
    
    fun findById(id: Int): Animal? {
        return animals[id]
    }
    fun findAll(): List<Animal> {
        return animals.values.toList()
    }
    fun delete(id: Int): Boolean {
        return animals.remove(id) != null
    }
}