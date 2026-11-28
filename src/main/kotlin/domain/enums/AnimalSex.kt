package domain.enums

enum class AnimalSex(val displayName: String) {
    MALE("Male"),
    FEMALE("Female"),
    UNKNOWN("Unknown");

    override fun toString(): String = displayName
}