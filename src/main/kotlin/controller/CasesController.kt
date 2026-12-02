package controller

import domain.CaseRescue
import domain.enums.Animals
import domain.enums.CaseCare
import domain.enums.CaseStatus
import javafx.beans.property.ReadOnlyObjectWrapper
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.*
import service.RescueCaseService
import java.time.LocalDate

class CasesController(
    private val service: RescueCaseService
) {


    private val caseItems = FXCollections.observableArrayList<CaseRescue>()

    @FXML
    private lateinit var casesTable: TableView<CaseRescue>

    @FXML
    private lateinit var caseIdColumn: TableColumn<CaseRescue, String>

    @FXML
    private lateinit var dateColumn: TableColumn<CaseRescue, String>

    @FXML
    private lateinit var locationColumn: TableColumn<CaseRescue, String>

    @FXML
    private lateinit var speciesColumn: TableColumn<CaseRescue, String>

    @FXML
    private lateinit var animalCountColumn: TableColumn<CaseRescue, Int>

    @FXML
    private lateinit var statusColumn: TableColumn<CaseRescue, String>


    @FXML
    private lateinit var caseIdField: TextField

    @FXML
    private lateinit var rescueDatePicker: DatePicker

    @FXML
    private lateinit var locationField: TextField

    @FXML
    private lateinit var speciesComboBox: ComboBox<Animals>

    @FXML
    private lateinit var animalCountSpinner: Spinner<Int>

    @FXML
    private lateinit var statusComboBox: ComboBox<CaseStatus>

    @FXML
    private lateinit var reportedConditionArea: TextArea

    @FXML
    private lateinit var assessmentArea: TextArea

    @FXML
    private lateinit var requiredCareComboBox: ComboBox<CaseCare>

    @FXML
    private lateinit var notesArea: TextArea

    @FXML
    private fun initialize() {
        speciesComboBox.items.setAll(
            Animals.entries
        )

        speciesComboBox.value = Animals.entries.first()

        requiredCareComboBox.items.setAll(
            CaseCare.entries
        )

        statusComboBox.items.setAll(
            CaseStatus.entries
        )
        statusComboBox.value = CaseStatus.entries.first()

        animalCountSpinner.valueFactory =
            SpinnerValueFactory.IntegerSpinnerValueFactory(
                1,
                20,
                1
            )
        setupTable()
        loadAllCases()

        casesTable.selectionModel.selectedItemProperty().addListener { _, _, selectedCase ->

            if (selectedCase != null) {
                loadCaseToForm(selectedCase)
            }
        }
    }

    private fun loadAllCases() {
        caseItems.setAll(service.getAllCases())
    }

    private fun formatCaseReference(caseId: Int): String {
        return "RC-${caseId.toString().padStart(3, '0')}"
    }

    private fun showInfo(title: String, message: String) {
        Alert(Alert.AlertType.INFORMATION).apply {
            this.title = title
            headerText = null
            contentText = message
        }.showAndWait()
    }

    private fun showError(title: String, message: String) {
        Alert(Alert.AlertType.ERROR).apply {
            this.title = title
            headerText = null
            contentText = message
        }.showAndWait()
    }

    private fun checkAction(title: String, header: String, message: String): Boolean {
        val confirmation = Alert(Alert.AlertType.CONFIRMATION).apply {
            this.title = title
            headerText = header
            contentText = message
        }

        return confirmation.showAndWait().filter { it == ButtonType.OK }.isPresent
    }

    private fun setupTable() {
        caseIdColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(formatCaseReference(cell.value.caseId))
        }

        dateColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.reportedDate.toString())
        }
        locationColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.location)
        }
        speciesColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.reportedSpecies.toString())
        }
        animalCountColumn.setCellValueFactory { cell ->
            ReadOnlyObjectWrapper(cell.value.animalCount)
        }
        statusColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.status.toString())
        }

        casesTable.items = caseItems
    }

    private fun loadCaseToForm(rescueCase: CaseRescue) {

        caseIdField.text = formatCaseReference(rescueCase.caseId)
        rescueDatePicker.value = rescueCase.reportedDate
        locationField.text = rescueCase.location
        speciesComboBox.value = rescueCase.reportedSpecies
        animalCountSpinner.valueFactory.value = rescueCase.animalCount
        statusComboBox.value = rescueCase.status
        reportedConditionArea.text = rescueCase.reportedCondition
        assessmentArea.text = rescueCase.initialAssessment
        requiredCareComboBox.value = rescueCase.requiredCare
        notesArea.text = rescueCase.description
    }

    @FXML
    private fun handleClear() {
        println("Clear cleacked")
        casesTable.selectionModel.clearSelection()

        locationField.clear()
        speciesComboBox.value = null
        reportedConditionArea.clear()
        assessmentArea.clear()
        requiredCareComboBox.value = null
        notesArea.clear()

        rescueDatePicker.value = LocalDate.now()
        statusComboBox.value = CaseStatus.entries.first()
        animalCountSpinner.valueFactory.value = 1

        caseIdField.clear()
    }

    @FXML
    private fun handleDel() {
        println("Delete cleacked")

        val selectCase = casesTable.selectionModel.selectedItem

        if (selectCase == null) {
            showError("No case selected", "Please select case")
            return
        }

        val confirmed = checkAction(
            "Delete Case",
            "Delete ${formatCaseReference(selectCase.caseId)}?",
            "Are you sure you want to delete?"
        )

        if (!confirmed) return

        val deleted = service.deleteCaseById(selectCase.caseId)

        if (deleted) {
            caseItems.remove(selectCase)
            handleClear()

            showInfo("Deleted", "Rescue Case deleted successfully")
        } else {
            showError("Delete failed", "Rescue Case could not be found")
        }


    }

    @FXML
    private fun handleSave() {
        try {
            val date = rescueDatePicker.value ?: throw IllegalArgumentException("Please select a date")

            val species = speciesComboBox.value ?: throw IllegalArgumentException("Please select species")

            val care = requiredCareComboBox.value ?: throw IllegalArgumentException("Please select a care")

            val status = statusComboBox.value ?: throw IllegalArgumentException("Please select status")

            println("Save cleacked")
            val selectCase = casesTable.selectionModel.selectedItem

            if (selectCase == null) {
                val newRescueCase = service.createCase(
                    reportedDate = date,
                    location = locationField.text,
                    species = species,
                    animalCount = animalCountSpinner.value,
                    reportedCondition = reportedConditionArea.text,
                    initialAssessment = assessmentArea.text,
                    requiredCare = care,
                    status = status,
                    description = notesArea.text
                )
                caseItems.add(newRescueCase)

                caseIdField.text = formatCaseReference(newRescueCase.caseId)
                casesTable.selectionModel.select(newRescueCase)

                showInfo("Saved", "Rescue Case created successfully")
            } else {
                val confirmed = checkAction(
                    "Update Rescue Case",
                    "Update ${formatCaseReference(selectCase.caseId)}?",
                    "Are you sure you want to update?"
                )

                if (!confirmed) return
                val updateCase = service.updateCase(
                    caseId = selectCase.caseId,
                    reportedDate = date,
                    location = locationField.text,
                    species = species,
                    animalCount = animalCountSpinner.value,
                    reportedCondition = reportedConditionArea.text,
                    initialAssessment = assessmentArea.text,
                    requiredCare = care,
                    status = status,
                    description = notesArea.text
                )

                casesTable.refresh()

                caseIdField.text = formatCaseReference(updateCase.caseId)

                showInfo("Updated", "Rescue Case updated successfully")
            }


        } catch (e: IllegalArgumentException) {
            showError("Error!", e.message ?: "Invalid Data")
        }

    }

}