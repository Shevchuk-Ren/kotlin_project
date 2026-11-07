package orchestrator

import domain.CaseRescue
import service.AnimalService
import service.CareResourcesService
import service.FacilityService
import service.RescueCaseService

class AnimalCaseOrchestrator(
    private val animalService: AnimalService,
    private val resourcesService: CareResourcesService,
    private val facilityService: FacilityService,
    private val caseService: RescueCaseService
) {
    fun getCaseIdList(): List<CaseRescue> {
        val items = caseService.getAllCases()
        println(items.toList())
        return items.toList()
    }
}