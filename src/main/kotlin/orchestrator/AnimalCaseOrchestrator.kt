package orchestrator

import domain.CaseRescue
import domain.Facility
import domain.enums.AnimalSex
import domain.enums.AnimalStatus
import domain.enums.Animals
import domain.enums.Availability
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
        facilityType: FacilityType?,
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
    
    fun updateAnimalCase(
        animalId: Int,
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

        val resources = resourcesService.findByAnimalId(animalId)
        ?: throw IllegalArgumentException("Resources with animal ID $animalId not found")
        
        val updateResources = resourcesService.update(
            rehabId = resources.rehabId,
            requirements = requirements,
            rehabilitationCase = rehabilitationCase,
            staffSkills = staffSkills ?: emptySet(),
            equipment = equipment ?: emptySet(),
            features = features ?: emptySet(),
            facilityType = facilityType,
            status = status,
            assignedFacility = assignedFacility
        )
        
        val updateAnimal = animalService.update(
            animalId = animalId,
            caseId = caseId,
            species = species, 
            sex = sex, 
            condition = condition
        )
        return AnimalCareRow( 
            animal = updateAnimal,
            resources = updateResources
        )
    }
    
    fun deleteAnimalCaseById(id: Int) {

        val animal = animalService.getById(id)
        ?: throw IllegalArgumentException("Animal $id not found")
        val resources = resourcesService.findByAnimalId(id)
        ?: throw IllegalArgumentException("Resources with animal ID $id not found")
        
        resourcesService.deleteById(resources.rehabId)
        animalService.deleteById(animal.animalId)
    }
    
    fun getAllFacilities(): List<Facility> {
        val allItems = facilityService.getAllItems()
        return allItems
    }
    
    fun checkFacilityCapacity(name: String): Int {
        return resourcesService.getAllResources().count{ it.assignedFacility == name }
        
    }
    fun getSuitableFacilities(
        species: Animals,
        requiredFeatures: Set<FacilityFeature>?,
        facilityType: FacilityType?,
        animalId: Int? = null
    ): List<Facility> {
        val allItems = facilityService.getAllItems()
        
        val suitable = allItems.filter { facility ->
            val isSpecies = species in facility.suitableSpecies
            
            val isType = facilityType == null || facility.types == facilityType
            
            val isFeatures = requiredFeatures == null || facility.features.containsAll(requiredFeatures)
            
            val isAvailable = facility.availability == Availability.AVAILABLE
            
            val checkFacility = facility.capacity > checkFacilityCapacity(facility.name)
        
            isSpecies && isType && isFeatures && isAvailable
        }
        return suitable
    }
}