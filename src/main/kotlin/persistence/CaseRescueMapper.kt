package persistence

import domain.CaseRescue
import domain.enums.Animals
import domain.enums.CaseCare
import domain.enums.CaseStatus
import persistence.dt0.CaseRescueData
import java.time.LocalDate
import java.time.LocalDateTime

fun CaseRescue.toData(): CaseRescueData {
    return CaseRescueData(
        caseId = caseId,
        reportedDate = reportedDate.toString(),
        location = location,
        species = reportedSpecies.name,
        animalCount = animalCount,
        reportedCondition = reportedCondition,
        initialAssessment = initialAssessment,
        requiredCare = requiredCare.name,
        status = status.name,
        description = description,
        caseDate = caseDate.toString()
    )
}

fun CaseRescueData.toDomain(): CaseRescue {
    return CaseRescue(
        reportedDate = LocalDate.parse(reportedDate),
        location = location,
        species = Animals.valueOf(species),
        animalCount = animalCount,
        reportedCondition = reportedCondition,
        initialAssessment = initialAssessment,
        requiredCare = CaseCare.valueOf(requiredCare),
        status = CaseStatus.valueOf(status),
        description = description,
        caseId = caseId,
        caseDate = LocalDateTime.parse(caseDate)
    )
}