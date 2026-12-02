package service

import domain.CarePlan
import domain.enums.Availability
import model.CareActivityInput
import model.CarePlanGenerationResult
import model.ScheduledCareActivity
import repository.CarePlanRepository
import java.time.LocalDate
import java.time.LocalTime

class CarePlanService(
    private val animalService: AnimalService,
    private val resourcesService: CareResourcesService,
    private val staffService: StaffService,
    private val availabilityService: StaffAvailabilityService,
    private val facilityService: FacilityService,
    private val equipmentService: EquipmentService,
    private val carePlanRepository: CarePlanRepository
) {


    private fun createScalaObject(
        className: String,
        vararg arguments: Any?
    ): Any {
        val clazz = Class.forName("planning.$className")

        val constructor = clazz.constructors.firstOrNull {
            it.parameterCount == arguments.size
        } ?: throw IllegalStateException(
            "Constructor not found for planning.$className"
        )

        return constructor.newInstance(*arguments)
    }

    private fun toMinutes(time: LocalTime): Int {
        return time.toSecondOfDay() / 60
    }

    private fun fromMinutes(minutes: Int): LocalTime {
        return LocalTime.MIDNIGHT.plusMinutes(minutes.toLong())
    }

    fun generate(
        date: LocalDate,
        activities: List<CareActivityInput>
    ): CarePlanGenerationResult {

        require(activities.isNotEmpty()) {
            "Please add care activities first"
        }

        require(
            activities.map { it.activityId }.distinct().size ==
                    activities.size
        ) {
            "Care activity IDs must be unique"
        }

        // 1. Registered animals and their care requirements

        val animals = animalService.getAllAnimals()
            .associateBy { it.animalId }

        val careResources = resourcesService.getAllResources()
            .associateBy { it.animalId }

        val activityIds = activities.map { it.activityId }.toSet()

        val scalaActivities = activities.map { activity ->

            val animal = animals[activity.animalId]
                ?: throw IllegalArgumentException(
                    "Animal #${activity.animalId} not found"
                )

            val resources = careResources[activity.animalId]
                ?: throw IllegalArgumentException(
                    "Care requirements for animal #${activity.animalId} not found"
                )

            require(
                activity.activityType in
                        resources.requirements.orEmpty()
            ) {
                "${activity.activityType} is not registered " +
                        "for animal #${activity.animalId}"
            }

            val dependencyId = activity.dependsOnActivityId

            if (dependencyId != null) {
                require(dependencyId in activityIds) {
                    "Dependency activity #$dependencyId not found"
                }

                val previous = activities.find {
                    it.activityId == dependencyId
                }

                require(previous?.animalId == activity.animalId) {
                    "Dependent activities must belong to the same animal"
                }

                require(dependencyId != activity.activityId) {
                    "An activity cannot depend on itself"
                }
            }

            val requirements =
                CareActivityRequirements.getRequirements(
                    activity.activityType
                )

            createScalaObject(
                "CareActivityInput",
                activity.activityId,
                activity.animalId,
                animal.species.name,
                activity.activityType.name,
                activity.durationMinutes,
                toMinutes(activity.earliestStart),
                toMinutes(activity.latestEnd),
                requirements.skills.map { it.name }.toSet(),
                requirements.equipment.map { it.name }.toSet(),
                requirements.features.map { it.name }.toSet(),
                requirements.facilityType?.name,
                resources.assignedFacility,
                dependencyId
            )
        }

        // 2. Staff and working intervals for the planning date

        val staffMembers = staffService.getAllItems()
            .associateBy { it.staffId }

        val scalaStaff = availabilityService.getAllItems()
            .filter { it.date == date }
            .mapNotNull { interval ->

                val member = staffMembers[interval.staffId]
                    ?: return@mapNotNull null

                createScalaObject(
                    "PlanningStaff",
                    member.staffId,
                    member.skills.map { it.name }.toSet(),
                    toMinutes(interval.startTime),
                    toMinutes(interval.endTime),
                    member.availability == Availability.AVAILABLE
                )
            }

        // 3. Facility snapshots

        val scalaFacilities = facilityService.getAllItems()
            .map { facility ->

                createScalaObject(
                    "PlanningFacility",
                    facility.facilityId,
                    facility.location.name,
                    facility.types.name,
                    facility.features.map { it.name }.toSet(),
                    facility.suitableSpecies.map { it.name }.toSet(),
                    facility.availability == Availability.AVAILABLE
                )
            }

        // 4. Equipment snapshots

        val scalaEquipment = equipmentService.getAllEquiptments()
            .map { equipment ->

                createScalaObject(
                    "PlanningEquipment",
                    equipment.equipmentId,
                    equipment.type.name,
                    equipment.location.name,
                    equipment.quantity,
                    equipment.availability == Availability.AVAILABLE
                )
            }

        // 5. Call Scala CarePlanGenerator.generate()

        val generatorClass =
            Class.forName("planning.CarePlanGenerator$")

        val generatorInstance = generatorClass
            .getField("MODULE$")
            .get(null)

        val generateMethod = generatorClass.methods.firstOrNull {
            it.name == "generate" && it.parameterCount == 4
        } ?: throw IllegalStateException(
            "Scala CarePlanGenerator.generate not found"
        )

        val scalaResult = generateMethod.invoke(
            generatorInstance,
            scalaActivities,
            scalaStaff,
            scalaFacilities,
            scalaEquipment
        ) ?: throw IllegalStateException(
            "Scala generator returned null"
        )

        // 6. Convert Scala result into Kotlin models

        val resultClass = scalaResult.javaClass

        val scalaScheduled = resultClass
            .getMethod("scheduled")
            .invoke(scalaResult) as List<*>

        val scalaUnscheduled = resultClass
            .getMethod("unscheduledActivityIds")
            .invoke(scalaResult) as List<*>

        val scheduled = scalaScheduled.map { item ->

            val result = requireNotNull(item)
            val clazz = result.javaClass

            fun number(name: String): Int {
                return (
                        clazz.getMethod(name).invoke(result) as Number
                        ).toInt()
            }

            fun ids(name: String): List<Int> {
                return (
                        clazz.getMethod(name).invoke(result) as List<*>
                        ).map { (it as Number).toInt() }
            }

            val activityId = number("activityId")

            val original = activities.find {
                it.activityId == activityId
            } ?: throw IllegalStateException(
                "Unknown scheduled activity #$activityId"
            )

            ScheduledCareActivity(
                activityId = activityId,
                animalId = number("animalId"),
                activityType = original.activityType,
                durationMinutes = original.durationMinutes,
                earliestStart = original.earliestStart,
                latestEnd = original.latestEnd,
                dependsOnActivityId = original.dependsOnActivityId,
                startTime = fromMinutes(number("startMinute")),
                endTime = fromMinutes(number("endMinute")),
                staffIds = ids("staffIds"),
                facilityId = number("facilityId"),
                equipmentIds = ids("equipmentIds")
            )
        }

        return CarePlanGenerationResult(
            scheduled = scheduled,
            unscheduledActivityIds = scalaUnscheduled.map {
                (it as Number).toInt()
            }
        )
    }


    fun saveCarePlan(
        date: LocalDate,
        result: CarePlanGenerationResult
    ): CarePlan {

        require(result.isComplete) {
            "Cannot save an incomplete care plan"
        }

        require(result.scheduled.isNotEmpty()) {
            "Cannot save an empty care plan"
        }

        val existingPlan = carePlanRepository.findByDate(date)

        return if (existingPlan != null) {

            existingPlan.updateDetails(result.scheduled)
            carePlanRepository.save(existingPlan)

        } else {

            val newPlan = CarePlan(
                date = date,
                activities = result.scheduled
            )

            carePlanRepository.save(newPlan)
        }
    }

    fun getAllCarePlans(): List<CarePlan> {
        return carePlanRepository.findAll()
    }

    fun getCarePlanByDate(date: LocalDate): CarePlan? {
        return carePlanRepository.findByDate(date)
    }

    fun deleteCarePlan(id: Int) {
        require(carePlanRepository.delete(id)) {
            "Care plan not found"
        }
    }

}
