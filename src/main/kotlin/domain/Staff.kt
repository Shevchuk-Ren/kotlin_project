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

    var name: String = name.trim()
        private set
    var role: StaffRole = role
        private set
    var availability: Availability = availability
        private set
    var skills: Set<StaffSkills> = skills
        private set

    init {
        validateDetails(name, skills)

    }

    companion object {
        private var nextStaffId = 1

        fun restoreNextId(lastId: Int) {
            nextStaffId = maxOf(lastId, nextStaffId, lastId + 1)
        }
    }

    private fun validateDetails(
        name: String,
        skills: Set<StaffSkills>
    ) {

        require(name.isNotBlank()) {
            "Staff name can't be empty"
        }

        require(skills.isNotEmpty()) {
            "Staff skills can't be empty"
        }

    }

    fun updateDetails(
        newName: String,
        newRole: StaffRole,
        newAvailability: Availability,
        newSkills: Set<StaffSkills>,
    ) {
        validateDetails(newName, newSkills)
        name = newName.trim()
        role = newRole
        availability = newAvailability
        skills = newSkills
    }
}