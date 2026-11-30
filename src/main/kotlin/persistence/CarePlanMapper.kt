package persistence

import domain.CarePlan
import domain.enums.CaseCare
import model.ScheduledCareActivity
import persistence.dt0.CarePlanData
import persistence.dt0.ScheduledCareActivityData
import java.time.LocalDate
import java.time.LocalTime

fun ScheduledCareActivity.toData(): ScheduledCareActivityData {
    return ScheduledCareActivityData(
        activityId = activityId,
        animalId = animalId,
        activityType = activityType.name,
        durationMinutes = durationMinutes,
        earliestStart = earliestStart.toString(),
        latestEnd = latestEnd.toString(),
        dependsOnActivityId = dependsOnActivityId,
        startTime = startTime.toString(),
        endTime = endTime.toString(),
        staffIds = staffIds,
        facilityId = facilityId,
        equipmentIds = equipmentIds
    )
}

fun ScheduledCareActivityData.toDomain(): ScheduledCareActivity {
    return ScheduledCareActivity(
        activityId = activityId,
        animalId = animalId,
        activityType = CaseCare.valueOf(activityType),
        durationMinutes = durationMinutes,
        earliestStart = LocalTime.parse(earliestStart),
        latestEnd = LocalTime.parse(latestEnd),
        dependsOnActivityId = dependsOnActivityId,
        startTime = LocalTime.parse(startTime),
        endTime = LocalTime.parse(endTime),
        staffIds = staffIds,
        facilityId = facilityId,
        equipmentIds = equipmentIds
    )
}

fun CarePlan.toData(): CarePlanData {
    return CarePlanData(
        planId = planId,
        date = date.toString(),
        activities = activities.map { it.toData() }
    )
}

fun CarePlanData.toDomain(): CarePlan {
    return CarePlan(
        date = LocalDate.parse(date),
        activities = activities.map { it.toDomain() },
        planId = planId
    )
}
