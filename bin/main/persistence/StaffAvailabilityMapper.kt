package persistence

import domain.StaffAvailability
import persistence.dt0.StaffAvailabilityData
import java.time.LocalDate
import java.time.LocalTime

fun StaffAvailability.toData(): StaffAvailabilityData {
    return StaffAvailabilityData(
        availabilityId = availabilityId,
        staffId = staffId,
        date = date.toString(),
        startTime = startTime.toString(),
        endTime = endTime.toString()
    )
}

fun StaffAvailabilityData.toDomain(): StaffAvailability {
    return StaffAvailability(
        staffId = staffId,
        date = LocalDate.parse(date),
        startTime = LocalTime.parse(startTime),
        endTime = LocalTime.parse(endTime),
        availabilityId = availabilityId
    )
}

