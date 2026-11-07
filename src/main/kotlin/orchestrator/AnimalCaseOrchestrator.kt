package orchestrator

import domain.CaseRescue
import domain.enums.AnimalSex
import domain.enums.AnimalStatus
import domain.enums.Animals
import domain.enums.CaseCare
import domain.enums.CaseStatus
import domain.enums.EquipmentType
import domain.enums.FacilityFeature
import domain.enums.FacilityType
import domain.enums.StaffSkills
import model.AnimalCareRow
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
    fun getCasesId(): List<Int> {
        val items = caseService.getAllCases().map {it.caseId}.sorted()
        println(items)
        return items
    }
    
    fun createAnimalCase(
        caseId: Int,
        species: Animals,
        sex: AnimalSex,
        condition: AnimalStatus,
        requirements: Set<CaseCare>,
        rehabilitationCase: String? = "",
        staffSkills: Set<StaffSkills>?,
        equipment: Set<EquipmentType>?,
        features: Set<FacilityFeature>?,
        facilityType: FacilityType,
        status: CaseStatus,
        assignedFacility: String? = "" 
    ): AnimalCareRow {
        val addAnimal = animalService.createAnimal(
            caseId = caseId,
            species = species,
            sex = sex,
            condition = condition
        ) 
        val checkAnimal = animalService.getById(addAnimal.animalId) ?: throw IllegalArgumentException("Animal case not created, try again")
        
        val addResources = resourcesService.createResources(
            animalId = checkAnimal.animalId,
            requirements = requirements,
            rehabilitationCase = rehabilitationCase,
            staffSkills = staffSkills ?: emptySet(),
            equipment = equipment ?: emptySet(),
            features = features ?: emptySet(),
            facilityType = facilityType,
            status = status,
            assignedFacility = assignedFacility
        )
        
        return AnimalCareRow( 
            animal = addAnimal,
            resources = addResources
        )
    }
}