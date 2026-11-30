package model

data class CarePlanGenerationResult(
    val scheduled: List<ScheduledCareActivity>,
    val unscheduledActivityIds: List<Int>
) {
    val isComplete: Boolean
        get() = unscheduledActivityIds.isEmpty()
}
