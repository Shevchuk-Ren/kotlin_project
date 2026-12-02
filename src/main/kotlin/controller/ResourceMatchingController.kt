package controller

import domain.enums.*
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.fxml.FXML
import javafx.scene.control.Label
import javafx.scene.control.TableColumn
import javafx.scene.control.TableView
import javafx.stage.Stage
import model.MatchingResultRow
import orchestrator.AnimalCaseOrchestrator

class ResourceMatchingController(
    private val orchestrator: AnimalCaseOrchestrator
) {

    @FXML
    private lateinit var matchingInfoLabel: Label

    @FXML
    private lateinit var matchingTable: TableView<MatchingResultRow>

    @FXML
    private lateinit var facilityColumn:
            TableColumn<MatchingResultRow, String>

    @FXML
    private lateinit var equipmentColumn:
            TableColumn<MatchingResultRow, String>

    @FXML
    private lateinit var staffColumn:
            TableColumn<MatchingResultRow, String>

    @FXML
    private fun initialize() {

        facilityColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.facility)
        }

        equipmentColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.equipment)
        }

        staffColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.staff)
        }
    }

    fun setMatchingRequirements(
        species: Animals,
        facilityType: FacilityType?,
        features: Set<FacilityFeature>,
        equipment: Set<EquipmentType>,
        skills: Set<StaffSkills>,
        preferredFacilityId: Int?,
        currentAnimalId: Int?
    ) {
        val matches = orchestrator.findResourceMatches(
            species = species,
            facilityType = facilityType,
            features = features,
            equipment = equipment,
            skills = skills,
            preferredFacilityId = preferredFacilityId,
            currentAnimalId = currentAnimalId
        )

        val rows = matches.map { match ->

            val facilityName =
                orchestrator.getMatchingFacilityName(match.facilityId)

            MatchingResultRow(
                facility = if (match.facilityId == preferredFacilityId) {
                    "$facilityName (Selected)"
                } else {
                    facilityName
                },
                equipment = orchestrator.getMatchingEquipmentNames(
                    match.equipmentIds
                ),
                staff = orchestrator.getMatchingStaffNames(
                    match.staffIds
                )
            )
        }

        matchingTable.items.setAll(rows)

        matchingInfoLabel.text = if (matches.isEmpty()) {
            "No valid resource combinations found for $species"
        } else {
            "$species — ${matches.size} valid resource combinations found"
        }
    }

    @FXML
    private fun handleClose() {
        (matchingInfoLabel.scene.window as Stage).close()
    }
}
