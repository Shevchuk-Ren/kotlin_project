package repository

import domain.Facility

class FacilityRepository {
    private val facilities = mutableMapOf<Int, Facility>()

    fun save(facility: Facility) {
        facilities[facility.facilityId] = facility
    }

    fun findById(id: Int): Facility? {
        return facilities[id]
    }

    fun findAll(): List<Facility> {
        return facilities.values.toList()
    }

    fun delete(id: Int): Boolean {
        return facilities.remove(id) != null
    }

    fun findByName(name: String): Facility? {
        return facilities.values.find { it.name == name }
    }
}