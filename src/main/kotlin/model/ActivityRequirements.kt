package model

import domain.enums.CaseCare
import domain.enums.EquipmentType
import domain.enums.FacilityFeature
import domain.enums.FacilityType
import domain.enums.StaffSkills

data class ActivityRequirements(
    val skills: Set<StaffSkills> = emptySet(),
    val equipment: Set<EquipmentType> = emptySet(),
    val features: Set<FacilityFeature> = emptySet(),
    val facilityType: FacilityType? = null
) 

