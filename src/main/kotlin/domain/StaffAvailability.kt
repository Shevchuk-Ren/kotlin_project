
package domain

import java.time.LocalDate
import java.time.LocalTime

class StaffAvailability(
    staffId: Int,
    date: LocalDate,
    startTime: LocalTime,
    endTime: LocalTime,
    val availabilityId: Int = nextAvailabilityId++
) {

    var staffId: Int = staffId
        private set

    var date: LocalDate = date
        private set

    var startTime: LocalTime = startTime
        private set

    var endTime: LocalTime = endTime
        private set

    companion object {
        private var nextAvailabilityId = 1

        fun restoreNextId(lastId: Int) {
            nextAvailabilityId = maxOf(lastId, nextAvailabilityId, lastId + 1)
        }
    }

    init {
        require(staffId > 0) {
            "Invalid staff ID"
        }

        require(startTime < endTime) {
            "End time must be later than start time"
        }
    }

    fun updateDetails(
        newStaffId: Int,
        newDate: LocalDate,
        newStartTime: LocalTime,
        newEndTime: LocalTime
    ) {
        require(newStaffId > 0) {
            "Invalid staff ID"
        }

        require(newStartTime < newEndTime) {
            "End time must be later than start time"
        }

        staffId = newStaffId
        date = newDate
        startTime = newStartTime
        endTime = newEndTime
    }
}
