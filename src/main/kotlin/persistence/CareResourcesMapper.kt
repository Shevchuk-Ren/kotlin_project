package persistence

import domain.CareResources
import domain.enums.*
import persistence.dt0.CareResourcesData


fun CareResources.toData(): CareResourcesData {
    return CareResourcesData(
        rehabId = rehabId,
        animalId = animalId,
        requirements = requirements?.map { it.name }?.toSet() ?: emptySet(),
        rehabilitationCase = rehabilitationCase,
        staffSkills = staffSkills?.map { it.name }?.toSet() ?: emptySet(),
        equipment = equipment?.map { it.name }?.toSet() ?: emptySet(),
        features = features?.map { it.name }?.toSet() ?: emptySet(),
        facilityType = facilityType?.name,
        status = status.name,
        assignedFacility = assignedFacility,
    )
}

fun CareResourcesData.toDomain(): CareResources {
    return CareResources(
        animalId = animalId,
        requirements = requirements.map { CaseCare.valueOf(it) }.toSet(),
        rehabilitationCase = rehabilitationCase,
        staffSkills = staffSkills?.map { StaffSkills.valueOf(it) }?.toSet(),
        equipment = equipment?.map { EquipmentType.valueOf(it) }?.toSet(),
        features = features?.map { FacilityFeature.valueOf(it) }?.toSet(),
        facilityType = facilityType?.let { FacilityType.valueOf(it) },
        status = CaseStatus.valueOf(status),
        assignedFacility = assignedFacility,
        rehabId = rehabId,
    )
}

