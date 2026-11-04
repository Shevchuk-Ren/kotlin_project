package domain.enums

enum class FacilityType(val displayName: String)  {
    AVIARY("Bird Aviary"),
    OUTDOOR_ENCLOSURE("Outdoor Enclosure"),
    INDOOR_ENCLOSURE("Indoor Enclosure"),
    QUARANTINE_ROOM("Quarantine Room"),
    MEDICAL_ROOM("Medical Room");

    override fun toString(): String = displayName
}