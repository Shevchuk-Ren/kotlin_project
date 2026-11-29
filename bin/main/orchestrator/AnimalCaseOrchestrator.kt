package orchestrator

import domain.Facility
import domain.enums.*
import model.AnimalCareRow
import model.MatchingResult
import service.AnimalService
import service.CareResourcesService
import service.FacilityService
import service.RescueCaseService
import service.ResourceMatchingService

class AnimalCaseOrchestrator(
    private val animalService: AnimalService,
    private val resourcesService: CareResourcesService,
    private val facilityService: FacilityService,
    private val caseService: RescueCaseService,
    private val matchingService: ResourceMatchingService
) {
    fun getCasesId(): List<Int> {
        val items = caseService.getAllCases().map { it.caseId }.sorted()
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
        assignedFacility: Int?
    ): AnimalCareRow {
        val addAnimal = animalService.createAnimal(
            caseId = caseId,
            species = species,
            sex = sex,
            condition = condition
        )
        val checkAnimal = animalService.getById(addAnimal.animalId)
            ?: throw IllegalArgumentException("Animal case not created, try again")

        val addResources = resourcesService.createResources(
            animalId = checkAnimal.animalId,
            requirements = requirements,
            rehabilitationCase = rehabilitationCase,
            staffSkills = staffSkills ?: emptySet(),
            equipment = equipment ?: emptySet(),
            features = features ?: emptySet(),
            facilityType = getFacilityTypeById(assignedFacility, facilityType),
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
        facilityType: FacilityType? = null,
        status: CaseStatus,
        assignedFacility: Int?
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
            facilityType = getFacilityTypeById(assignedFacility, facilityType),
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

    fun checkRescueCaseCapacity(id: Int, animalId: Int? = null): Boolean {
        val case = caseService.getCaseById(id)
        val count =
            animalService.getAllAnimals().count { it.caseId == id && (animalId == null || it.animalId == animalId) }

        return count == case?.animalCount
    }

    fun checkFacilityCapacity(id: Int, animalId: Int? = null): Int {
        return resourcesService.getAllResources()
            .count { it.assignedFacility == id && (animalId == null || it.animalId != animalId) }

    }

    fun getSuitableFacilities(
        species: Animals,
        requiredFeatures: Set<FacilityFeature>?,
        facilityType: FacilityType?,
        animalId: Int?
    ): List<Facility> {
        val allItems = facilityService.getAllItems()

        val suitable = allItems.filter { facility ->
            val isSpecies = species in facility.suitableSpecies

            val isType = facilityType == null || facility.types == facilityType

            val isFeatures = requiredFeatures == null || facility.features.containsAll(requiredFeatures)

            val isAvailable = facility.availability == Availability.AVAILABLE

            val checkFacility = facility.capacity > checkFacilityCapacity(facility.facilityId, animalId)

            isSpecies && isType && isFeatures && isAvailable && checkFacility
        }
        return suitable
    }

    fun checkAssignedFacility(
        assignedFacility: Int,
        species: Animals,
        requiredFeatures: Set<FacilityFeature>?,
        facilityType: FacilityType?,
        animalId: Int? = null,
    ): Boolean {
        val facility =
            facilityService.getById(assignedFacility) ?: throw IllegalArgumentException("Assigned facility not found")
        val isSpecies = facility.suitableSpecies.contains(species)

        val isType = facilityType == null || facility.types == facilityType

        val isFeatures = requiredFeatures == null || facility.features.containsAll(requiredFeatures)

        val isAvailable = facility.availability == Availability.AVAILABLE

        val checkFacility = facility.capacity > checkFacilityCapacity(facility.facilityId, animalId)


        return isSpecies && isType && isFeatures && isAvailable && checkFacility
    }

    fun getFacilityTypeById(id: Int?, type: FacilityType? = null): FacilityType? {
        if (id != null && type == null) {
            val facility = facilityService.getById(id) ?: throw IllegalArgumentException("Facility by $id not found")

            return facility.types
        }
        return type
    }

    fun getFacilityNameById(facilityId: Int?): String {
        if (facilityId == null) return "-"

        val facility = facilityService.getById(facilityId) ?: return "Unknown Facility"

        return "${facility.name} - ${facility.location}"
    }

    fun getAllAnimalCaseItems(): List<AnimalCareRow> {
        val animals = animalService.getAllAnimals()


        return animals.map { animal ->
            val resources = resourcesService.findByAnimalId(animal.animalId)
                ?: throw IllegalStateException(
                    "Resources not found for animal ${animal.animalId}"
                )
            AnimalCareRow(
                animal = animal,
                resources = resources
            )
        }

    }
    
    fun findResourceMatches(
    species: Animals,
    facilityType: FacilityType?,
    features: Set<FacilityFeature>,
    equipment: Set<EquipmentType>,
    skills: Set<StaffSkills>,
    preferredFacilityId: Int?,
    currentAnimalId: Int?
): List<MatchingResult> {

    return matchingService.findMatches(
        species = species,
        facilityType = facilityType,
        features = features,
        equipment = equipment,
        skills = skills,
        preferredFacilityId = preferredFacilityId,
        currentAnimalId = currentAnimalId
    )
}
fun getMatchingFacilityName(id: Int): String =
    matchingService.getFacilityName(id)

fun getMatchingEquipmentNames(ids: List<Int>): String =
    matchingService.getEquipmentNames(ids)

fun getMatchingStaffNames(ids: List<Int>): String =
    matchingService.getStaffNames(ids)
}