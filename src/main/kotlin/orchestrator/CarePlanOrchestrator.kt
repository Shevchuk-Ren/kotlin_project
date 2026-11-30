
package orchestrator

import model.CareActivityInput
import model.CarePlanGenerationResult
import service.CarePlanService
import service.ResourceMatchingService
import java.time.LocalDate

class CarePlanOrchestrator(
    private val carePlanService: CarePlanService,
    private val matchingService: ResourceMatchingService
) {

    fun generateCarePlan(
        date: LocalDate,
        activities: List<CareActivityInput>
    ): CarePlanGenerationResult {
        return carePlanService.generate(date, activities)
    }

    fun getStaffNames(ids: List<Int>): String {
        return matchingService.getStaffNames(ids)
    }

    fun getFacilityName(id: Int): String {
        return matchingService.getFacilityName(id)
    }

    fun getEquipmentNames(ids: List<Int>): String {
        return matchingService.getEquipmentNames(ids)
    }
}
