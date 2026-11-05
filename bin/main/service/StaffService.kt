package service

import domain.Staff
import domain.enums.Availability
import domain.enums.StaffRole
import domain.enums.StaffSkills
import repository.StaffRepository

class StaffService(private val repository: StaffRepository) {
    fun create(
        name: String,
        role: StaffRole,
        availability: Availability,
        skills: Set<StaffSkills>

    ): Staff {

        val addStaff = Staff(
            name = name.trim(),
            role = role,
            availability = availability,
            skills = skills
        )


        repository.save(addStaff)

        return addStaff
    }

    fun getAllItems(): List<Staff> {
        return repository.findAll()
    }

    fun getById(id: Int): Staff? {
        return repository.findById(id)
    }

    fun deleteById(id: Int): Boolean {
        return repository.delete(id)
    }

    fun update(
        staffId: Int,
        name: String,
        role: StaffRole,
        availability: Availability,
        skills: Set<StaffSkills>
    ): Staff {

        val updateStaff =
            repository.findById(staffId) ?: throw IllegalArgumentException("Staff memnber $staffId not found")

        updateStaff.updateDetails(
            newName = name,
            newRole = role,
            newAvailability = availability,
            newSkills = skills
        )
        repository.save(updateStaff)

        return updateStaff
    }
}