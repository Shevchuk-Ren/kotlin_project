package persistence.dto

import domain.enums.CaseCare
import kotlinx.serialization.Serializable

@Serializable
data class CaseRescueData(
    val caseId: Int,
    val reportedDate: String,
    val location: String,
    val species: String,
    val animalCount: Int = 0,
    val reportedCondition: String,
    val initialAssessment: String,
    val requiredCare: CaseCare,
    val status: String,
    val description: String = "",
    val caseDate: String
)