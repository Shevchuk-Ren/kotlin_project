package ui.controller

import domain.enums.CaseStatus
import domain.enums.Animals
import domain.enums.CaseCare
import domain.CaseRescue
import repository.RescueCaseRepository
import service.RescueCaseService

import javafx.fxml.FXML
import javafx.scene.control.*
// import javafx.scene.control.ComboBox
// import javafx.scene.control.DatePicker
// import javafx.scene.control.Spinner
// import javafx.scene.control.SpinnerValueFactory
// import javafx.scene.control.TableView
// import javafx.scene.control.TextArea
// import javafx.scene.control.TextField
import javafx.collections.FXCollections
import javafx.beans.property.ReadOnlyObjectWrapper
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.FXML
import java.time.LocalDate

class CasesController {
    private val repository = RescueCaseRepository()
    private val service = RescueCaseService(repository)

    private val caseItems = FXCollections.observableArrayList<CaseRescue>()

    @FXML
    private lateinit var casesTable: TableView<CaseRescue>

    @FXML
    private lateinit var referenceColumn: TableColumn<CaseRescue, String>

    @FXML
    private lateinit var dateColumn: TableColumn<CaseRescue, String>

    @FXML
    private lateinit var locationColumn: TableColumn<CaseRescue, String>

    @FXML
    private lateinit var speciesColumn: TableColumn<CaseRescue, String>

    @FXML
    private lateinit var animalsColumn: TableColumn<CaseRescue, Int>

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
        
        animalCountSpinner.valueFactory = 
            SpinnerValueFactory.IntegerSpinnerValueFactory(
                1,
                20,
                1
            )
    }
    
    private fun formatCaseReference(caseId: Int): String {
        return "RC-${caseId.toString().padStart(3, "0")}"
    }
    
    @FXML
    private fun handleClear() {
        println("Clear cleacked")
        locationField.clear()
        speciesComboBox.value = null
        reportedConditionArea.clear()
        assessmentArea.clear()
        requiredCareComboBox.value = null
        notesArea.clear()

        // Restore defaults
        rescueDatePicker.value = LocalDate.now()
        statusComboBox.value = CaseStatus.entries.first()
        animalCountSpinner.valueFactory.value = 1

        // Reference is managed by the domain/service layer
        // Do not generate a new ID here
        caseIdField.clear()
    }
    @FXML
    private fun handleDel() {
        println("Delete cleacked")
    }
    @FXML
    private fun handleSave() {
        println("Save cleacked")
    }

}