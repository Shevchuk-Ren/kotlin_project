package repository

import domain.Equipment

class EquipmentRepository {
    private val equipments = mutableMapOf<Int, Equipment>()
    
    fun save(equipment: Equipment) {
        equipments[equipment.equipmentId] = equipment
    }
    
    fun findById(id: Int): Equipment? {
        return equipments[id]
    }
    fun findAll(): List<Equipment> {
        return equipments.values.toList()
    }
    fun delete(id: Int): Boolean {
        return equipments.remove(id) != null
    }
}