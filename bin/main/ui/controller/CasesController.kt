package ui.controller

import domain.enums.CaseStatus
import domain.enums.Animals
import domain.enums.CaseCare

import javafx.fxml.FXML
import javafx.scene.control.ComboBox
import javafx.scene.control.DatePicker
import javafx.scene.control.Spinner
import javafx.scene.control.SpinnerValueFactory
import javafx.scene.control.TableView
import javafx.scene.control.TextArea
import javafx.scene.control.TextField
import java.time.LocalDate

class CasesController {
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