
package planning

import scala.jdk.CollectionConverters.*

final case class CareActivityInput(
    activityId: Int,
    animalId: Int,
    species: String,
    activityType: String,
    durationMinutes: Int,
    earliestStart: Int,
    latestEnd: Int,
    requiredSkills: java.util.Set[String],
    requiredEquipment: java.util.Set[String],
    requiredFeatures: java.util.Set[String],
    requiredFacilityType: String,
    requiredFacilityId: java.lang.Integer,
    dependsOnActivityId: java.lang.Integer
)

final case class PlanningStaff(
    staffId: Int,
    skills: java.util.Set[String],
    availableFrom: Int,
    availableUntil: Int,
    available: Boolean
)

final case class PlanningFacility(
    facilityId: Int,
    location: String,
    facilityType: String,
    features: java.util.Set[String],
    suitableSpecies: java.util.Set[String],
    available: Boolean
)

final case class PlanningEquipment(
    equipmentId: Int,
    equipmentType: String,
    location: String,
    quantity: Int,
    available: Boolean
)

final case class ScheduledActivity(
    activityId: Int,
    animalId: Int,
    activityType: String,
    startMinute: Int,
    endMinute: Int,
    staffIds: java.util.List[java.lang.Integer],
    facilityId: Int,
    equipmentIds: java.util.List[java.lang.Integer]
)

final case class CarePlanResult(
    scheduled: java.util.List[ScheduledActivity],
    unscheduledActivityIds: java.util.List[java.lang.Integer]
)


object CarePlanGenerator {

  private val timeStep = 5

  private def toSet(
      values: java.util.Set[String]
  ): Set[String] =
    Option(values)
      .map(_.asScala.toSet)
      .getOrElse(Set.empty[String])

  private def overlaps(
      startA: Int,
      endA: Int,
      startB: Int,
      endB: Int
  ): Boolean =
    startA < endB && startB < endA

  def generate(
      activities: java.util.List[CareActivityInput],
      staff: java.util.List[PlanningStaff],
      facilities: java.util.List[PlanningFacility],
      equipment: java.util.List[PlanningEquipment]
  ): CarePlanResult = {

    val tasks = activities.asScala.toVector
    val workers = staff.asScala.toVector
    val rooms = facilities.asScala.toVector
    val tools = equipment.asScala.toVector

    require(tasks.map(_.activityId).distinct.size == tasks.size,
      "Activity IDs must be unique")

    // Staff must be available, qualified and not already booked.
    def availableTeams(
        activity: CareActivityInput,
        start: Int,
        end: Int,
        booked: Vector[ScheduledActivity]
    ): Vector[Vector[PlanningStaff]] = {

      val required = toSet(activity.requiredSkills)

      val candidates = workers
        .filter { worker =>
          worker.available &&
          worker.availableFrom <= start &&
          worker.availableUntil >= end &&
          !booked.exists { existing =>
            existing.staffIds.asScala.exists(
              _.intValue() == worker.staffId
            ) &&
            overlaps(
              start, end,
              existing.startMinute, existing.endMinute
            )
          }
        }
        // Staff can have several availability intervals.
        .groupBy(_.staffId)
        .values
        .map(_.head)
        .toVector
        .sortBy(_.staffId)

      // Find the smallest teams covering all required skills.
      (1 to candidates.size).iterator
        .map { size =>
          candidates.combinations(size)
            .filter { team =>
              val skills = team
                .flatMap(worker => toSet(worker.skills))
                .toSet

              required.subsetOf(skills)
            }
            .toVector
        }
        .find(_.nonEmpty)
        .getOrElse(Vector.empty)
    }

    // Find facilities matching the animal and activity.
    def suitableFacilities(
        activity: CareActivityInput,
        start: Int,
        end: Int,
        booked: Vector[ScheduledActivity]
    ): Vector[PlanningFacility] = {

      val requiredFeatures = toSet(activity.requiredFeatures)

      rooms.filter { room =>
        room.available &&
        toSet(room.suitableSpecies).contains(activity.species) &&
        Option(activity.requiredFacilityType)
          .forall(_ == room.facilityType) &&
        Option(activity.requiredFacilityId)
          .forall(_.intValue() == room.facilityId) &&
        requiredFeatures.subsetOf(toSet(room.features)) &&
        !booked.exists { existing =>
          existing.facilityId == room.facilityId &&
          overlaps(
            start, end,
            existing.startMinute, existing.endMinute
          )
        }
      }.sortBy(_.facilityId)
    }

    // Choose one available unit of every required equipment type.
    def equipmentOptions(
        activity: CareActivityInput,
        room: PlanningFacility,
        start: Int,
        end: Int,
        booked: Vector[ScheduledActivity]
    ): Vector[Vector[PlanningEquipment]] = {

      val requiredTypes =
        toSet(activity.requiredEquipment).toVector.sorted

      requiredTypes.foldLeft(
        Vector(Vector.empty[PlanningEquipment])
      ) { (combinations, requiredType) =>

        val available = tools.filter { tool =>
          val inUse = booked.count { existing =>
            overlaps(
              start, end,
              existing.startMinute, existing.endMinute
            ) &&
            existing.equipmentIds.asScala.exists(
              _.intValue() == tool.equipmentId
            )
          }

          tool.available &&
          tool.equipmentType == requiredType &&
          tool.location == room.location &&
          tool.quantity > inUse
        }

        for {
          combination <- combinations
          tool <- available
          if !combination.exists(
            _.equipmentId == tool.equipmentId
          )
        } yield combination :+ tool
      }
    }

    // Generate valid placements for one activity.
    def placements(
        activity: CareActivityInput,
        booked: Vector[ScheduledActivity]
    ): Iterator[ScheduledActivity] = {

      val latestStart =
        activity.latestEnd - activity.durationMinutes

      if (
        activity.durationMinutes <= 0 ||
        activity.earliestStart < 0 ||
        activity.latestEnd > 1440 ||
        latestStart < activity.earliestStart
      ) {
        Iterator.empty
      } else {

        val previousEnd =
          Option(activity.dependsOnActivityId)
            .flatMap { id =>
              booked.find(_.activityId == id.intValue())
            }
            .map(_.endMinute)
            .getOrElse(activity.earliestStart)

        val firstStart =
          math.max(activity.earliestStart, previousEnd)

        // Same animal cannot receive two simultaneous procedures.
        val starts =
          (firstStart to latestStart by timeStep).iterator
            .filter { start =>
              val end = start + activity.durationMinutes

              !booked.exists { existing =>
                existing.animalId == activity.animalId &&
                overlaps(
                  start, end,
                  existing.startMinute, existing.endMinute
                )
              }
            }

        for {
          start <- starts
          end = start + activity.durationMinutes
          room <- suitableFacilities(
            activity, start, end, booked
          ).iterator
          team <- availableTeams(
            activity, start, end, booked
          ).iterator
          selectedEquipment <- equipmentOptions(
            activity, room, start, end, booked
          ).iterator
        } yield ScheduledActivity(
          activityId = activity.activityId,
          animalId = activity.animalId,
          activityType = activity.activityType,
          startMinute = start,
          endMinute = end,
          staffIds = team
            .map(w => java.lang.Integer.valueOf(w.staffId))
            .asJava,
          facilityId = room.facilityId,
          equipmentIds = selectedEquipment
            .map(t => java.lang.Integer.valueOf(t.equipmentId))
            .asJava
        )
      }
    }

    // A dependency must belong to the same animal.
    def readyActivities(
        remaining: Vector[CareActivityInput],
        booked: Vector[ScheduledActivity]
    ): Vector[CareActivityInput] = {

      remaining.filter { activity =>
        Option(activity.dependsOnActivityId).forall { id =>
          tasks.exists { prerequisite =>
            prerequisite.activityId == id.intValue() &&
            prerequisite.animalId == activity.animalId
          } &&
          booked.exists(_.activityId == id.intValue())
        }
      }
    }

    // Recursive backtracking: search for a complete plan.
    def search(
        remaining: Vector[CareActivityInput],
        booked: Vector[ScheduledActivity]
    ): Option[Vector[ScheduledActivity]] = {

      if (remaining.isEmpty) {
        Some(booked)
      } else {
        val ready = readyActivities(remaining, booked)

        if (ready.isEmpty) {
          None
        } else {
          // Schedule the activity with the tightest window.
          val next = ready.minBy { activity =>
            (
              activity.latestEnd -
                activity.earliestStart -
                activity.durationMinutes,
              activity.activityId
            )
          }

          placements(next, booked)
            .map { candidate =>
              search(
                remaining.filterNot(
                  _.activityId == next.activityId
                ),
                booked :+ candidate
              )
            }
            .collectFirst {
              case Some(plan) => plan
            }
        }
      }
    }

    // If no complete plan exists, produce a valid partial plan.
    def partialPlan(
        remaining: Vector[CareActivityInput],
        booked: Vector[ScheduledActivity]
    ): Vector[ScheduledActivity] = {

      val ready = readyActivities(remaining, booked)

      if (ready.isEmpty) {
        booked
      } else {
        val next = ready.minBy { activity =>
          (
            activity.latestEnd -
              activity.earliestStart -
              activity.durationMinutes,
            activity.activityId
          )
        }

        val candidate = placements(next, booked).take(1).toVector

        partialPlan(
          remaining.filterNot(
            _.activityId == next.activityId
          ),
          booked ++ candidate
        )
      }
    }

    val scheduled =
      search(tasks, Vector.empty)
        .getOrElse(partialPlan(tasks, Vector.empty))
        .sortBy(a => (a.startMinute, a.activityId))

    val scheduledIds = scheduled.map(_.activityId).toSet

    val unscheduled = tasks
      .filterNot(a => scheduledIds.contains(a.activityId))
      .map(a => java.lang.Integer.valueOf(a.activityId))

    CarePlanResult(
      scheduled = scheduled.asJava,
      unscheduledActivityIds = unscheduled.asJava
    )
  }
}
