package service

import domain.CaseRescue
import repository.RescueCaseRepository
import domain.enums.CaseStatus
import domain.enums.Animals
import domain.enums.CaseCare
import java.time.LocalDate

class RescueCaseService(private val repository: RescueCaseRepository) {
    fun createCase(
        reportedDate: LocalDate,
        location: String,
        species: Animals,
        animalCount: Int = 0,
        reportedCondition: String,
        initialAssessment: String,
        requiredCare: CaseCare,
        status: CaseStatus,
        description: String = ""
    ): CaseRescue {
        
        val rescueCase = CaseRescue(
            reportedDate = reportedDate,
            location = location.trim(),
            species = species,
            animalCount = animalCount,
            reportedCondition = reportedCondition.trim(),
            initialAssessment = initialAssessment.trim(),
            requiredCare = requiredCare,
            status = status,
            description = description.trim()
        )


        repository.save(rescueCase)

        return rescueCase
    }

    fun getAllCases(): List<CaseRescue> {
        return repository.findAll()
    }
    fun getCaseById(id: Int): CaseRescue? {
        return repository.findById(id)
    }
    fun deleteCaseById(id: Int): Boolean {
        return repository.delete(id)
    }
    fun updateCase(
        caseId: Int,
        reportedDate: LocalDate,
        location: String,
        species: Animals,
        animalCount: Int,
        reportedCondition: String,
        initialAssessment: String,
        requiredCare: CaseCare,
        status: CaseStatus,
        description: String): CaseRescue {

            val rescueCase = repository.findById(caseId) ?: throw IllegalArgumentException("Case $caseId not found")

            rescueCase.updateDetails(
                newreportedDate = reportedDate,
                newlocation = location,
                newspecies = species,
                newanimalCount = animalCount,
                newreportedCondition = reportedCondition,
                newinitialAssessment = initialAssessment,
                newrequiredCare = requiredCare,
                newstatus = status,
                newdescription = description

            )
            repository.save(rescueCase)

            return rescueCase
        }
    
    fun getAllCaseIds(): List<Int> {
        return repository.findAll().map { it.caseId }.toList()
    }

}
