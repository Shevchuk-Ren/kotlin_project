package domain.enums

enum class StaffSkills(val displayName: String) {
    HANDLING("Wildlife Handling"),
    MEDICINE("Veterinary Medicine"),
    REHABILITATION("Rehabilitation"),
    FEEDING("Animal Feeding"),
    TRANSPORT("Transport"),
    RECORD_KEEPER("Record Keeper"),
    AID("First Aid"),
    SURGEON("Surgeon"),
    MAINTENANCE("Enclosure Maintenance");

    override fun toString() = displayName
}