package domain.enums

enum class CaseCare(val displayName: String) {
    AID("First Aid"),
    ASSESSMENT("Veterinary Assessment"),
    MEDICATION("Medication"),
    WOUND_CARE("Wound Care"),
    MONITORING("Health Monitoring"),
    REHABILITATION("Rehabilitation"),
    FEEDING("Feeding Assistance"),
    HYDRATION("Hydration"),
    QUARANTINE("Quarantine Care"),
    CLEANING("Enclosure Cleaning");

    override fun toString(): String = displayName
    
}