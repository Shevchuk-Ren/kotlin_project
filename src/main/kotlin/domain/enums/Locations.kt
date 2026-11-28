package domain.enums

enum class Locations(val displayName: String) {
    RESCUE_CENTRE("Rescue Centre"),
    REHABILITATION_CENTRE("Rehabilitation Centre"),
    VETERINARY_CLINIC("Veterinary Clinic"),
    BIRD_SHELTER("Bird Shelter"),
    SMALL_MAMMAL_SHELTER("Small Mammal Shelter"),
    LARGE_MAMMAL_SHELTER("Large Mammal Shelter"),
    QUARANTINE("Quarantine"),
    EMERGENCY_CARE("Emergency Care"),
    VEHICLE("Vehicle");

    override fun toString(): String = displayName
}