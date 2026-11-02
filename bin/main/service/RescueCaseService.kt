package service

import domain.CaseRescue
import domain.enums.CaseStatus
import domain.enums.Animals
import domain.enums.CaseCare

import java.time.LocalDate

class RescueCaseService(private val repository: RescueCaseRepositoty) {
    fun createCase(
        reportedDate: LocalDate,
        location: String,
        species: Animals,
        animalCount: Int = 0,
        reportedCondition: String,
        initialAssessmentL String,
        requiredCare: CaseCare,
        status: CaseStatus,
        description: String = ""
    ): CaseCare {
        
        // val rescueCase = CaseRescue(
            
        // )
    val rescueCase = CaseRescue(
            rescueDate = rescueDate,
            location = location.trim(),
            species = species,
            numberOfAnimals = numberOfAnimals,
            reportedCondition = reportedCondition.trim(),
            initialAssessment = initialAssessment.trim(),
            requiredCare = requiredCare,
            status = status,
            notes = notes.trim()
        )

        repository.save(rescueCase)

        return rescueCase
    }

    fun getAllCases(): List<CaseRescue> {
        return repository.findAll()
    }
    
}
