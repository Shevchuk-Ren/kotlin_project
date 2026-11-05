package domain.enums

enum class FacilityFeature(val displayName: String) {
    MEDICAL_TREATMENT("Medical Treatment"),
    TEMPERATURE_CONTROL("Temperature Control"),
    QUARANTINE("Quarantine"),
    OUTDOOR_ACCESS("Outdoor Access"),
    FLIGHT_SPACE("Flight Space"),
    HEATING("Heating"),
    WATER_ACCESS("Water Access"),
    SURGERY("Surgery"),
    REHABILITATION("Rehabilitation");

    override fun toString(): String = displayName
}