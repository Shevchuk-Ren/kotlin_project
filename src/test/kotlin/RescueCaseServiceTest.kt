
import domain.enums.Animals
import domain.enums.CaseCare
import domain.enums.CaseStatus
import repository.RescueCaseRepository
import service.RescueCaseService

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RescueCaseServiceTest {

    @Test
    fun `create case generates ID and saves record`() {

        val repository = RescueCaseRepository()
        val service = RescueCaseService(repository)

        val rescueCase = service.createCase(
            reportedDate = LocalDate.of(2026, 11, 2),
            location = "Greenwich",
            species = Animals.FOX,
            animalCount = 3,
            reportedCondition = "Injured foxes",
            initialAssessment = "Assessment required",
            requiredCare = CaseCare.MEDICAL_TREATMENT,
            status = CaseStatus.OPEN,
            description = "Found near road"
        )

        assertEquals(1, rescueCase.caseId)
        assertNotNull(service.getCaseById(rescueCase.caseId))
        assertEquals(1, service.getAllCases().size)
    }

    @Test
    fun `delete removes existing case`() {

        val repository = RescueCaseRepository()
        val service = RescueCaseService(repository)

        val rescueCase = service.createCase(
            reportedDate = LocalDate.of(2026, 11, 2),
            location = "London",
            species = Animals.FOX,
            animalCount = 1,
            reportedCondition = "Weak",
            initialAssessment = "Pending",
            requiredCare = CaseCare.OBSERVATION,
            status = CaseStatus.OPEN,
            description = ""
        )

        assertTrue(service.deleteCaseById(rescueCase.caseId))
        assertTrue(service.getAllCases().isEmpty())
    }
}
