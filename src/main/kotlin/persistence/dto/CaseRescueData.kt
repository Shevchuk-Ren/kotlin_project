package persistence.dto

import domain.enums.Animals
import domain.enums.CaseCare
import domain.enums.CaseStatus
import java.time.LocalDate
import java.time.LocalDateTime

data class CaseRescueData(
    val caseId: Int,
    val reportedDate: LocalDate,
    val location: String,
    val species: Animals,
    val animalCount: Int = 0,
    val reportedCondition: String,
    val initialAssessment: String,
    val requiredCare: CaseCare,
    val status: CaseStatus,
    val description: String = "",
    val caseDate: LocalDateTime
)