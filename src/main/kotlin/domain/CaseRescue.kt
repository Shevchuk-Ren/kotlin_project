package domain

import domain.enums.Animals
import domain.enums.CaseCare
import domain.enums.CaseStatus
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
    description: String = "",
    val caseId: Int = nextCaseId++,
    val caseDate: LocalDateTime = LocalDateTime.now()
) {


    //    val caseDate: LocalDateTime = LocalDateTime.now()
    var reportedSpecies: Animals = species
        private set
    var reportedDate: LocalDate = reportedDate
        private set
    var initialAssessment: String = initialAssessment
        private set
    var animalCount: Int = animalCount
        private set
    var reportedCondition: String = reportedCondition
        private set
    var description: String = description
        private set

    var location: String = location
        private set

    var status: CaseStatus = status
        private set

    var requiredCare: CaseCare = requiredCare
        private set


    init {
        validateDetails(location, reportedCondition, animalCount)

    }

//    val caseId: Int = nextCaseId++

    companion object {
        private var nextCaseId = 1

        fun restoreNextId(lastId: Int) {
            nextCaseId = maxOf(lastId, nextCaseId, lastId + 1)
        }
    }

    private fun validateDetails(
        location: String,
        condition: String,
        animalCount: Int
    ) {

        require(location.isNotBlank()) {
            "Location can't be empty"
        }

        require(condition.isNotBlank()) {
            "Condition can't be empty"
        }

        require(animalCount > 0) {
            "Animal count must be greater than 0"
        }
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

    fun updateDetails(
        newreportedDate: LocalDate,
        newlocation: String,
        newspecies: Animals,
        newanimalCount: Int,
        newreportedCondition: String,
        newinitialAssessment: String,
        newrequiredCare: CaseCare,
        newstatus: CaseStatus,
        newdescription: String
    ) {
        validateDetails(newlocation, newreportedCondition, newanimalCount)

        reportedSpecies = newspecies
        reportedDate = newreportedDate
        initialAssessment = newinitialAssessment.trim()
        animalCount = newanimalCount
        reportedCondition = newreportedCondition.trim()
        description = newdescription.trim()
        location = newlocation
        status = newstatus
        requiredCare = newrequiredCare
    }


}