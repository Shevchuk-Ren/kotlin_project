package service

import domain.Equipment
import repository.EquipmentRepository
import domain.enums.Locations
import domain.enums.EquipmentType
import domain.enums.Availability

class EquipmentService(private val repository: EquipmentRepository) {
    
    fun createEquipment(
        type: EquipmentType,
        location: Locations,
        quantity: Int = 0,
        availability: Availability
    ): Equipment {
        
        val addEquipment = Equipment(
            type = type,
            location = location,
            quantity = quantity,
            availability = availability
        )


        repository.save(addEquipment)

        return addEquipment
    }

    fun getAllEquiptments(): List<Equipment> {
        return repository.findAll()
    }
    fun getEquiptmentById(id: Int): Equipment? {
        return repository.findById(id)
    }
    fun deleteEquipmentById(id: Int): Boolean {
        return repository.delete(id)
    }
    fun updateEquipment(
        equipmentId: Int,
        type: EquipmentType,
        location: Locations,
        quantity: Int,
        availability: Availability): Equipment {
            val editEquipment = repository.findById(equipmentId) ?: throw IllegalArgumentException("Equipment $equipmentId not found")

            editEquipment.updateDetails(
                newType = type,
                newLocation = location,
                newQuantity = quantity,
                newAvailability = availability

            )
            repository.save(editEquipment)
            return editEquipment
        } 

}