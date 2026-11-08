package persistence.dto

import domain.enums.Availability
import domain.enums.StaffRole
import domain.enums.StaffSkills

data class StaffData(
    val staffId: Int,
    val name: String,
    val role: StaffRole,
    val availability: Availability,
    val skills: Set<StaffSkills>
)
