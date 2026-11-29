package model

data class FacilityOption(
    val id: Int,
    val label: String
) {
    override fun toString(): String = label
}
