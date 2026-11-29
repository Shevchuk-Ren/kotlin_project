package domain

import domain.enums.Availability
import domain.enums.StaffRole
import domain.enums.StaffSkills

class Staff(
    name: String,
    role: StaffRole,
    availability: Availability,
    skills: Set<StaffSkills>,
    val staffId: Int = nextStaffId++
) {

    var name: String = name
        private set
    var role: StaffRole = role
        private set
    var availability: Availability = availability
        private set
    var skills: Set<StaffSkills> = skills
        private set

    companion object {
        private var nextStaffId = 1

        fun restoreNextId(lastId: Int) {
            nextStaffId = maxOf(lastId, nextStaffId, lastId + 1)
        }
    }

    fun updateDetails(
        newName: String,
        newRole: StaffRole,
        newAvailability: Availability,
        newSkills: Set<StaffSkills>,
    ) {
        name = newName
        role = newRole
        availability = newAvailability
        skills = newSkills
    }
}