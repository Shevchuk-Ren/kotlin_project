package persistence.dt0


import kotlinx.serialization.Serializable

@Serializable
data class AppData(
    val schemaVersion: Int = 1,
    val rescueCases: List<CaseRescueData> = emptyList(),
    val facilities: List<FacilityData> = emptyList(),
    val equipments: List<EquipmentData> = emptyList(),
    val staff: List<StaffData> = emptyList(),
    val animals: List<AnimalData> = emptyList(),
    val careResurces: List<CareResourcesData> = emptyList(),
    val staffAvailability: List<StaffAvailabilityData> = emptyList(),
    val carePlans: List<CarePlanData> = emptyList()
)
