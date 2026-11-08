package domain

import domain.enums.CaseCare
import domain.enums.CaseStatus
import domain.enums.EquipmentType
import domain.enums.FacilityFeature
import domain.enums.FacilityType
import domain.enums.StaffSkills

class CareResources(
    animalId: Int,
    requirements: Set<CaseCare>,
    rehabilitationCase: String? = "",
    staffSkills: Set<StaffSkills>? = emptySet(),
    equipment: Set<EquipmentType>? = emptySet(),
    features: Set<FacilityFeature>? = emptySet(),
    facilityType: FacilityType?,
    status: CaseStatus,
    assignedFacility: String? = "") {
        val rehabId: Int = nextRehabId++
        var requirements: Set<CaseCare>? = requirements
            private set
        var rehabilitationCase: String? = rehabilitationCase
            private set
        var staffSkills: Set<StaffSkills>? = staffSkills
            private set
        var equipment: Set<EquipmentType>? = equipment
            private set
        var features: Set<FacilityFeature>? = features
            private set
        var facilityType: FacilityType? = facilityType
            private set
        var status: CaseStatus? = status
            private set
        var assignedFacility: String? = assignedFacility
            private set
        var animalId: Int = animalId
            private set
        
        companion object {
            private var nextRehabId = 1
            }
            
        fun updateDetails(
            newRequirements: Set<CaseCare>,
            newRehabilitationCase: String? = "",
            newStaffSkills: Set<StaffSkills>,
            newEquipment: Set<EquipmentType>,
            newFeatures: Set<FacilityFeature>,
            newFacilityType: FacilityType,
            newStatus: CaseStatus,
            newAssignedFacility: String?
    ) {
        requirements = newRequirements
        rehabilitationCase = newRehabilitationCase
        staffSkills = newStaffSkills
        equipment = newEquipment
        features = newFeatures
        facilityType = newFacilityType
        status = newStatus
        assignedFacility = newAssignedFacility
    }
            
    }