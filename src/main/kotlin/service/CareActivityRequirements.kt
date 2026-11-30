package service

import domain.enums.CaseCare
import domain.enums.EquipmentType
import domain.enums.FacilityFeature
import domain.enums.StaffSkills
import model.ActivityRequirements

object CareActivityRequirements {
    fun getRequirements(
        activityType: CaseCare
    ): ActivityRequirements {

        return when (activityType) {

            CaseCare.ASSESSMENT -> ActivityRequirements(
                skills = setOf(StaffSkills.MEDICINE),
                equipment = setOf(EquipmentType.EXAMINATION)
            )

            CaseCare.AID -> ActivityRequirements(
                skills = setOf(StaffSkills.AID),
                equipment = setOf(EquipmentType.AID)
            )

            CaseCare.MEDICATION -> ActivityRequirements(
                skills = setOf(StaffSkills.MEDICINE)
            )

            CaseCare.WOUND_CARE -> ActivityRequirements(
                skills = setOf(StaffSkills.MEDICINE),
                equipment = setOf(EquipmentType.AID)
            )

            CaseCare.MONITORING -> ActivityRequirements(
                skills = setOf(StaffSkills.MEDICINE)
            )

            CaseCare.REHABILITATION -> ActivityRequirements(
                skills = setOf(StaffSkills.REHABILITATION),
                features = setOf(FacilityFeature.REHABILITATION)
            )

            CaseCare.FEEDING -> ActivityRequirements(
                skills = setOf(StaffSkills.FEEDING),
                equipment = setOf(EquipmentType.FEEDING)
            )

            CaseCare.HYDRATION -> ActivityRequirements(
                skills = setOf(StaffSkills.FEEDING)
            )

            CaseCare.QUARANTINE -> ActivityRequirements(
                skills = setOf(StaffSkills.HANDLING),
                features = setOf(FacilityFeature.QUARANTINE)
            )

            CaseCare.CLEANING -> ActivityRequirements(
                skills = setOf(StaffSkills.MAINTENANCE)
            )
        }
    }
}