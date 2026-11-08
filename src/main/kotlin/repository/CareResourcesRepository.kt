package repository

import domain.CareResources

class CareResourcesRepository {
    private val resources = mutableMapOf<Int, CareResources>()
    
    fun save(careResurces: CareResources) {
        resources[careResurces.rehabId] = careResurces
    }
    
    fun findById(id: Int): CareResources? {
        return resources[id]
    }
    fun findAll(): List<CareResources> {
        return resources.values.toList()
    }
    fun delete(id: Int): Boolean {
        return resources.remove(id) != null
    }
    fun findByAnimalId(animalId: Int): CareResources? {
        return resources.values.find{it.animalId == animalId}
    }
}