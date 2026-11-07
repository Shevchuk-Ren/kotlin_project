package model

import domain.Animal
import domain.CareResources

data class AnimalCareRow(
    val animal: Animal,
    val resources: CareResources?
    
)
