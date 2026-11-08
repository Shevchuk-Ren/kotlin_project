package persistence.dto

import domain.enums.*

data class CareResourcesData(
    val rehabId: Int,
    val animalId: Int,
    val requirements: Set<CaseCare>,
    val rehabilitationCase: String? = "",
    val staffSkills: Set<StaffSkills>? = emptySet(),
    val equipment: Set<EquipmentType>? = emptySet(),
    val features: Set<FacilityFeature>? = emptySet(),
    val facilityType: FacilityType?,
    val status: CaseStatus,
    val assignedFacility: Int?
)
