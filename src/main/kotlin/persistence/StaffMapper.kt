package persistence

import domain.Staff
import domain.enums.Availability
import domain.enums.StaffRole
import domain.enums.StaffSkills
import persistence.dt0.StaffData


fun Staff.toData(): StaffData {
    return StaffData(
        staffId = staffId,
        name = name,
        role = role.name,
        availability = availability.name,
        skills = skills.map { it.name }.toSet(),
    )
}

fun StaffData.toDomain(): Staff {
    return Staff(
        name = name,
        role = StaffRole.valueOf(name),
        availability = Availability.valueOf(availability),
        skills = skills.map { StaffSkills.valueOf(it) }.toSet(),
        staffId = staffId,
    )
}

