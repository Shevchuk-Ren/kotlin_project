package service

import domain.StaffAvailability
import repository.StaffAvailabilityRepository
import java.time.LocalDate
import java.time.LocalTime

class StaffAvailabilityService(
    private val repository: StaffAvailabilityRepository,
    private val staffService: StaffService
) {
    fun getAllItems(): List<StaffAvailability> {
        return repository.findAll()
            .sortedWith(
                compareBy<StaffAvailability> { it.date }
                    .thenBy { it.startTime }
            )
    }

    fun getById(id: Int): StaffAvailability? {
        return repository.findById(id)
    }

    fun getByStaffId(staffId: Int): List<StaffAvailability> {
        return repository.findByStaffId(staffId)
    }

    fun create(
        staffId: Int,
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime
    ): StaffAvailability {

        validateDetails(
            staffId = staffId,
            date = date,
            startTime = startTime,
            endTime = endTime
        )

        val availability = StaffAvailability(
            staffId = staffId,
            date = date,
            startTime = startTime,
            endTime = endTime
        )

        return repository.save(availability)
    }

    fun update(
        availabilityId: Int,
        staffId: Int,
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime
    ): StaffAvailability {

        val availability = repository.findById(availabilityId)
            ?: throw IllegalArgumentException(
                "Staff availability record not found"
            )

        validateDetails(
            staffId = staffId,
            date = date,
            startTime = startTime,
            endTime = endTime,
            excludeId = availabilityId
        )

        availability.updateDetails(
            newStaffId = staffId,
            newDate = date,
            newStartTime = startTime,
            newEndTime = endTime
        )

        return repository.save(availability)
    }

    fun deleteById(id: Int) {
        if (!repository.delete(id)) {
            throw IllegalArgumentException(
                "Staff availability record not found"
            )
        }
    }

    private fun validateDetails(
        staffId: Int,
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        excludeId: Int? = null
    ) {

        val staffExists = staffService.getAllItems()
            .any { it.staffId == staffId }

        require(staffExists) {
            "Selected staff member does not exist"
        }

        require(startTime < endTime) {
            "End time must be later than start time"
        }

        val hasConflict = repository.findByStaffId(staffId)
            .any { existing ->

                existing.availabilityId != excludeId &&
                        existing.date == date &&
                        startTime < existing.endTime &&
                        existing.startTime < endTime
            }

        require(!hasConflict) {
            "This staff member already has an overlapping availability period"
        }
    }
}