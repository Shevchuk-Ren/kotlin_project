package model

import domain.Animal
import domain.CareResources

data class AnimalCareRow(
    val animal: Animal,
    val resources: CareResources
    
    

) {
    override fun toString(): String {
        return "A-${animal.animalId.toString().padStart(2, '0')} - ${animal.species}"
    }
}
