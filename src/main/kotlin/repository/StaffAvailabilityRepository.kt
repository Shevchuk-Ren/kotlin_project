package repository

import domain.StaffAvailability

class StaffAvailabilityRepository {

    private val availabilities = mutableMapOf<Int, StaffAvailability>()
    
    fun save(availability: StaffAvailability): StaffAvailability {
        availabilities[availability.availabilityId] = availability
        return availability
    }
    
    fun findById(id: Int): StaffAvailability? {
        return availabilities[id]
    }
    fun findAll(): List<StaffAvailability> {
        return availabilities.values.toList()
    }
    fun delete(id: Int): Boolean {
        return availabilities.remove(id) != null
    }
    
    fun findByStaffId(staffId: Int): List<StaffAvailability> {
        return availabilities.values
            .filter { it.staffId == staffId }
            .sortedWith(
                compareBy<StaffAvailability> { it.date }
                    .thenBy { it.startTime }
            )
    }
}