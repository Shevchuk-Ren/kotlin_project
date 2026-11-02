package domain

import domain.enums.CaseStatus
import domain.enums.Animals
import domain.enums.CaseCare

import java.time.LocalDate
import java.time.LocalDateTime

class CaseRescue(
    reportedDate: LocalDate,
    location: String,
    species: Animals,
    animalCount: Int = 0,
    reportedCondition: String,
    initialAssessment: String,
    requiredCare: CaseCare,
    status: CaseStatus,
    description: String = ""
) {

    val caseId: Int = nextCaseId++
    val caseDate: LocalDateTime = LocalDateTime.now()
    val reportedSpecies: Animals = species
    var reportedDate: LocalDate = reportedDate
        private set
    val initialAssessment: String = initialAssessment
    val animalCount: Int = animalCount
    val reportedCondition: String = reportedCondition
    val description: String = description

    var location: String = location
        private set

    var status: CaseStatus = status
        private set
    
    var requiredCare: CaseCare = requiredCare
        private set

    


    companion object {
        private var nextCaseId = 1
    }

    fun updateLocation(updatedLoc: String) {
        location = updatedLoc
    }

    fun updateStatus(updatedStatus: CaseStatus) {
        status = updatedStatus
    }

    fun updateCare(updatedCare: CaseCare) {
        requiredCare = updatedCare
    }


}