package domain.enums

enum class EquipmentType(val displayName: String) {
    TRANSPORT("Transport Cage"),
    INCUBATOR("Incubator"),
    PROTECTIVE("Protective Equipment"),
    EXAMINATION("Examination Kit"),
    AID("First Aid Kit"),
    HEATING("Heating Pad"),
    SURGICAL("Surgical Kit"),
    FEEDING("Feeding Equipment"),
    SCALE("Weighing Scale"),
    PTOTECTIVE("Protective Equipment");

    override fun toString(): String = displayName
}