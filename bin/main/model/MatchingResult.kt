package model

data class MatchingResult(
    val facilityId: Int,
    val equipmentIds: List<Int>,
    val staffIds: List<Int>
)
