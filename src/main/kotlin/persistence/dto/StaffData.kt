package persistence.dto

import kotlinx.serialization.Serializable


@Serializable
data class StaffData(
    val staffId: Int,
    val name: String,
    val role: String,
    val availability: String,
    val skills: Set<String>
)
