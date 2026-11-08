package service

import domain.CareResources
import domain.enums.CaseCare
import domain.enums.CaseStatus
import domain.enums.EquipmentType
import domain.enums.FacilityFeature
import domain.enums.FacilityType
import domain.enums.StaffSkills
import repository.CareResourcesRepository
import kotlin.math.asin

class CareResourcesService(private val repository: CareResourcesRepository) {
    fun createResources(
        animalId: Int,
        requirements: Set<CaseCare>,
        rehabilitationCase: String? = "",
        staffSkills: Set<StaffSkills>,
        equipment: Set<EquipmentType>,
        features: Set<FacilityFeature>,
        facilityType: FacilityType?,
        status: CaseStatus,
        assignedFacility: String?
    ): CareResources {
        
        val addResources = CareResources(
        animalId = animalId,
        requirements = requirements,
        rehabilitationCase = rehabilitationCase,
        staffSkills = staffSkills,
        equipment = equipment,
        features = features,
        facilityType = facilityType,
        status = status,
        assignedFacility = assignedFacility
        )


        repository.save(addResources)

        return addResources
    }

    fun getAllResources(): List<CareResources> {
        return repository.findAll()
    }
    fun getById(id: Int): CareResources? {
        return repository.findById(id)
    }
    fun deleteById(id: Int): Boolean {
        return repository.delete(id)
    }
    fun findByAnimalId(id: Int): CareResources? {
        return repository.findByAnimalId(id)
    }
    fun update(
        rehabId: Int,
        requirements: Set<CaseCare>,
        rehabilitationCase: String? = "",
        staffSkills: Set<StaffSkills>,
        equipment: Set<EquipmentType>,
        features: Set<FacilityFeature>,
        facilityType: FacilityType,
        status: CaseStatus,
        assignedFacility: String?): CareResources {
            val editResources = repository.findById(rehabId) ?: throw IllegalArgumentException("Equipment $rehabId not found")

            editResources.updateDetails(
                newRequirements = requirements,
                newRehabilitationCase = rehabilitationCase,
                newStaffSkills = staffSkills,
                newEquipment = equipment,
                newFeatures = features,
                newFacilityType = facilityType,
                newStatus = status,
                newAssignedFacility = assignedFacility
            )
            repository.save(editResources)
            return editResources
        } 
}