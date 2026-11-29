
package matching

import scala.jdk.CollectionConverters.*

// Immutable data received from Kotlin

final case class AnimalRequirements(
    species: String,
    facilityType: String,                 // null = any type
    features: java.util.Set[String],
    equipmentTypes: java.util.Set[String],
    staffSkills: java.util.Set[String],
    preferredFacilityId: java.lang.Integer // null = none
)

final case class FacilityInput(
    id: Int,
    name: String,
    location: String,
    capacity: Int,
    occupied: Int,
    suitableSpecies: java.util.Set[String],
    facilityType: String,
    features: java.util.Set[String],
    available: Boolean
)

final case class EquipmentInput(
    id: Int,
    equipmentType: String,
    location: String,
    quantity: Int,
    available: Boolean
)

final case class StaffInput(
    id: Int,
    name: String,
    skills: java.util.Set[String],
    available: Boolean
)

// Result returned to Kotlin
final case class ResourceMatch(
    facilityId: Int,
    equipmentIds: java.util.List[java.lang.Integer],
    staffIds: java.util.List[java.lang.Integer]
)

object ResourceMatcher {

    private def suitableFacility(
        facility: FacilityInput,
        requirements: AnimalRequirements
    ): Boolean = {

        val speciesMatches =
            facility.suitableSpecies.contains(requirements.species)

        val typeMatches =
            requirements.facilityType == null ||
            facility.facilityType == requirements.facilityType

        val featuresMatch =
            facility.features.containsAll(requirements.features)

        val hasCapacity =
            facility.capacity > facility.occupied

        facility.available &&
        speciesMatches &&
        typeMatches &&
        featuresMatch &&
        hasCapacity
    }

    // All possible equipment selections for one facility.
    // One equipment record is selected for each required type.
    private def equipmentCombinations(
        facility: FacilityInput,
        requiredTypes: Set[String],
        equipment: Vector[EquipmentInput]
    ): Vector[Vector[EquipmentInput]] = {

        val availableAtCentre = equipment.filter(e =>
            e.available &&
            e.quantity > 0 &&
            e.location == facility.location
        )

        requiredTypes.toVector.sorted.foldLeft(
            Vector(Vector.empty[EquipmentInput])
        ) { (combinations, requiredType) =>

            val candidates = availableAtCentre
                .filter(_.equipmentType == requiredType)
                .sortBy(_.id)

            combinations.flatMap(existing =>
                candidates.map(candidate => existing :+ candidate)
            )
        }
    }

    // Find minimal teams whose combined skills cover all requirements.
    private def staffCombinations(
        requiredSkills: Set[String],
        staff: Vector[StaffInput]
    ): Vector[Vector[StaffInput]] = {

        if (requiredSkills.isEmpty) {
            return Vector(Vector.empty[StaffInput])
        }

        val candidates = staff
            .filter(s =>
                s.available &&
                s.skills.asScala.exists(requiredSkills.contains)
            )
            .sortBy(_.id)

        val allAvailableSkills = candidates
            .flatMap(_.skills.asScala)
            .toSet

        if (!requiredSkills.subsetOf(allAvailableSkills)) {
            return Vector.empty
        }

        // A team covers all required skills.
        def covers(team: Vector[StaffInput]): Boolean = {
            val teamSkills = team
                .flatMap(_.skills.asScala)
                .toSet

            requiredSkills.subsetOf(teamSkills)
        }

        (1 to candidates.size).iterator
            .flatMap(size => candidates.combinations(size))
            .filter(covers)
            .filter { team =>
                // Do not include redundant staff in a recommendation.
                !team.indices.exists { index =>
                    covers(team.patch(index, Nil, 1))
                }
            }
            .toVector
    }

    def findMatches(
        requirements: AnimalRequirements,
        facilities: java.util.List[FacilityInput],
        equipment: java.util.List[EquipmentInput],
        staff: java.util.List[StaffInput]
    ): java.util.List[ResourceMatch] = {

        val requiredEquipment =
            requirements.equipmentTypes.asScala.toSet

        val requiredSkills =
            requirements.staffSkills.asScala.toSet

        val equipmentItems = equipment.asScala.toVector
        val staffItems = staff.asScala.toVector

        val teams = staffCombinations(
            requiredSkills,
            staffItems
        )

        val matchingFacilities = facilities.asScala
            .filter(suitableFacility(_, requirements))
            .toVector
            .sortBy(_.id)

        val matches = matchingFacilities.flatMap { facility =>

            val equipmentOptions = equipmentCombinations(
                facility,
                requiredEquipment,
                equipmentItems
            )

            for {
                selectedEquipment <- equipmentOptions
                selectedStaff <- teams
            } yield {
                ResourceMatch(
                    facilityId = facility.id,
                    equipmentIds = selectedEquipment
                        .map(e => java.lang.Integer.valueOf(e.id))
                        .asJava,
                    staffIds = selectedStaff
                        .map(s => java.lang.Integer.valueOf(s.id))
                        .asJava
                )
            }
        }

        // Preferred Facility first, if it produced valid matches.
        val sorted = matches.sortBy { result =>
            val isPreferred =
                requirements.preferredFacilityId != null &&
                result.facilityId ==
                    requirements.preferredFacilityId.intValue()

            (if (isPreferred) 0 else 1, result.facilityId)
        }

        sorted.asJava
    }
}
