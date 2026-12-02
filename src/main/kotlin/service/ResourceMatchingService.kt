package service

import domain.enums.*
import model.MatchingResult

class ResourceMatchingService(
    private val facilityService: FacilityService,
    private val equipmentService: EquipmentService,
    private val staffService: StaffService,
    private val resourcesService: CareResourcesService
) {

    // Create Scala case class instances without
    // compile-time dependencies on Scala classes.
    private fun createScalaObject(
        className: String,
        vararg arguments: Any?
    ): Any {
        val clazz = Class.forName("matching.$className")

        val constructor = clazz.constructors.firstOrNull {
            it.parameterCount == arguments.size
        } ?: throw IllegalStateException(
            "Constructor not found for matching.$className"
        )

        return constructor.newInstance(*arguments)
    }

    fun findMatches(
        species: Animals,
        facilityType: FacilityType?,
        features: Set<FacilityFeature>,
        equipment: Set<EquipmentType>,
        skills: Set<StaffSkills>,
        preferredFacilityId: Int?,
        currentAnimalId: Int?
    ): List<MatchingResult> {

        // 1. Animal requirements from the JavaFX form
        val requirements = createScalaObject(
            "AnimalRequirements",
            species.name,
            facilityType?.name,
            features.map { it.name }.toSet(),
            equipment.map { it.name }.toSet(),
            skills.map { it.name }.toSet(),
            preferredFacilityId
        )

        // 2. Current facility allocations
        val allocations = resourcesService.getAllResources()

        // 3. Facility snapshots
        val facilities = facilityService.getAllItems().map { facility ->

            val occupied = allocations.count { allocation ->
                allocation.assignedFacility == facility.facilityId &&
                        allocation.animalId != currentAnimalId
            }

            createScalaObject(
                "FacilityInput",
                facility.facilityId,
                facility.name,
                facility.location.name,
                facility.capacity,
                occupied,
                facility.suitableSpecies.map { it.name }.toSet(),
                facility.types.name,
                facility.features.map { it.name }.toSet(),
                facility.availability == Availability.AVAILABLE
            )
        }

        // 4. Equipment snapshots
        val equipments = equipmentService.getAllEquiptments().map { item ->

            createScalaObject(
                "EquipmentInput",
                item.equipmentId,
                item.type.name,
                item.location.name,
                item.quantity,
                item.availability == Availability.AVAILABLE
            )
        }

        // 5. Staff snapshots
        val staff = staffService.getAllItems().map { member ->

            createScalaObject(
                "StaffInput",
                member.staffId,
                member.name,
                member.skills.map { it.name }.toSet(),
                member.availability == Availability.AVAILABLE
            )
        }

        // 6. Call Scala ResourceMatcher.findMatches()
        val matcherClass = Class.forName("matching.ResourceMatcher$")

        val matcherInstance = matcherClass
            .getField("MODULE$")
            .get(null)

        val matchingMethod = matcherClass.methods.firstOrNull {
            it.name == "findMatches" && it.parameterCount == 4
        } ?: throw IllegalStateException(
            "Scala ResourceMatcher.findMatches not found"
        )

        val scalaResults = matchingMethod.invoke(
            matcherInstance,
            requirements,
            facilities,
            equipments,
            staff
        ) as? List<*> ?: throw IllegalStateException(
            "Scala matcher returned an invalid result"
        )

        // 7. Convert Scala results to Kotlin MatchingResult
        return scalaResults.map { result ->

            val match = requireNotNull(result) {
                "Scala matcher returned a null match"
            }

            val resultClass = match.javaClass

            val facilityId = (
                    resultClass.getMethod("facilityId").invoke(match) as Number
                    ).toInt()

            val equipmentIds = (
                    resultClass.getMethod("equipmentIds").invoke(match) as List<*>
                    ).map { (it as Number).toInt() }

            val staffIds = (
                    resultClass.getMethod("staffIds").invoke(match) as List<*>
                    ).map { (it as Number).toInt() }

            MatchingResult(
                facilityId = facilityId,
                equipmentIds = equipmentIds,
                staffIds = staffIds
            )
        }
    }

    // Names for JavaFX matching results

    fun getFacilityName(id: Int): String {
        val facility = facilityService.getAllItems()
            .find { it.facilityId == id }

        return facility?.let {
            "${it.name} - ${it.location}"
        } ?: "Unknown Facility #$id"
    }

    fun getEquipmentNames(ids: List<Int>): String {
        val equipments = equipmentService.getAllEquiptments()

        return ids.map { id ->
            val equipment = equipments.find {
                it.equipmentId == id
            }

            equipment?.let {
                "${it.type} (#${it.equipmentId})"
            } ?: "Unknown Equipment #$id"

        }.joinToString(", ").ifEmpty { "Not required" }
    }

    fun getStaffNames(ids: List<Int>): String {
        val staff = staffService.getAllItems()

        return ids.map { id ->
            val member = staff.find {
                it.staffId == id
            }

            member?.let {
                "${it.name} (#${it.staffId})"
            } ?: "Unknown Staff #$id"

        }.joinToString(", ").ifEmpty { "Not required" }
    }
}
