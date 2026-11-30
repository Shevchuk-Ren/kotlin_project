package persistence

import domain.*
import persistence.dt0.AppData
import repository.*

class DataPersistenceService(
    private val persistenceManager: PersistenceManager,
    private val rescueCaseRepository: RescueCaseRepository,
    private val facilityRepository: FacilityRepository,
    private val equipmentRepository: EquipmentRepository,
    private val staffRepository: StaffRepository,
    private val animalRepository: AnimalRepository,
    private val careResourcesRepository: CareResourcesRepository,
    private val staffAvailabilityRepository: StaffAvailabilityRepository,
    private val carePlanRepository: CarePlanRepository
) {

    fun saveData() {
        val data = AppData(
            rescueCases = rescueCaseRepository.findAll()
                .map { it.toData() },

            facilities = facilityRepository.findAll()
                .map { it.toData() },

            equipments = equipmentRepository.findAll()
                .map { it.toData() },

            staff = staffRepository.findAll()
                .map { it.toData() },

            animals = animalRepository.findAll()
                .map { it.toData() },

            careResurces = careResourcesRepository.findAll()
                .map { it.toData() },
            
            staffAvailability = staffAvailabilityRepository.findAll().map {it.toData() },
            carePlans = carePlanRepository.findAll().map { it.toData() }
        )

        persistenceManager.save(data)
    }

    fun loadData() {
        val data = persistenceManager.load()

        // 1. Restore domain objects
        val restoredCases = data.rescueCases.map { it.toDomain() }
        val restoredFacilities = data.facilities.map { it.toDomain() }
        val restoredEquipment = data.equipments.map { it.toDomain() }
        val restoredStaff = data.staff.map { it.toDomain() }
        val restoredAnimals = data.animals.map { it.toDomain() }
        val restoredResources = data.careResurces.map { it.toDomain() }
        val restoredStaffAvailability = data.staffAvailability.map { it.toDomain() }
        val restoredCarePlans = data.carePlans.map { it.toDomain() }

        // 2. Restore repositories
        restoredCases.forEach { rescueCaseRepository.save(it) }
        restoredFacilities.forEach { facilityRepository.save(it) }
        restoredEquipment.forEach { equipmentRepository.save(it) }
        restoredStaff.forEach { staffRepository.save(it) }
        restoredAnimals.forEach { animalRepository.save(it) }
        restoredResources.forEach { careResourcesRepository.save(it) }
        restoredStaffAvailability.forEach {staffAvailabilityRepository.save(it)}
        restoredCarePlans.forEach {carePlanRepository.save(it)}

        // 3. Restore ID generators
        CaseRescue.restoreNextId(
            restoredCases.maxOfOrNull { it.caseId } ?: 0
        )

        Facility.restoreNextId(
            restoredFacilities.maxOfOrNull { it.facilityId } ?: 0
        )

        Equipment.restoreNextId(
            restoredEquipment.maxOfOrNull { it.equipmentId } ?: 0
        )

        Staff.restoreNextId(
            restoredStaff.maxOfOrNull { it.staffId } ?: 0
        )

        Animal.restoreNextId(
            restoredAnimals.maxOfOrNull { it.animalId } ?: 0
        )

        CareResources.restoreNextId(
            restoredResources.maxOfOrNull { it.rehabId } ?: 0
        )
        StaffAvailability.restoreNextId(restoredStaffAvailability.maxOfOrNull {it.availabilityId} ?: 0)
        
        CarePlan.restoreNextId(restoredCarePlans.maxOfOrNull { it.planId } ?: 0)
    }
}
