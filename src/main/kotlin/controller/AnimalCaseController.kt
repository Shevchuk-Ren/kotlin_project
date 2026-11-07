package controller

import domain.Animal
import domain.CareResources
import domain.enums.AnimalSex
import domain.enums.AnimalStatus
import domain.enums.Animals
import domain.enums.CaseStatus
import domain.enums.FacilityType
import javafx.beans.property.ReadOnlyObjectWrapper
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.layout.GridPane
import model.AnimalCareRow
import repository.RescueCaseRepository
import service.RescueCaseService
import java.time.LocalDate

class AnimalCaseController {
    
    private val animalCareItems = FXCollections.observableArrayList<AnimalCareRow>()

    // table
    @FXML
    private lateinit var animalsCareTable: TableView<AnimalCareRow>
    @FXML
    private lateinit var animalIdColumn: TableColumn<AnimalCareRow, String>
    @FXML
    private lateinit var rescueIdColumn: TableColumn<AnimalCareRow, String>
        @FXML
    private lateinit var speciesColumn: TableColumn<AnimalCareRow, String>
    @FXML
    private lateinit var statusColumn: TableColumn<AnimalCareRow, String>
    @FXML
    private lateinit var facilityColumn: TableColumn<AnimalCareRow, String>
    
    // GRID
    // fiels for animal class
    @FXML
    private lateinit var animalIdField: TextField

    @FXML
    private lateinit var caseCombobox: ComboBox<Int>

    @FXML
    private lateinit var speciesComboBox: ComboBox<Animals>

    @FXML
    private lateinit var sexComboBox: ComboBox<AnimalSex>
    @FXML
    private lateinit var conditionComboBox: ComboBox<AnimalStatus>
    
    // fields for care resources
    @FXML
    private lateinit var requirementsGrid: GridPane
    @FXML
    private lateinit var rehCaseTextArea: TextArea
    @FXML
    private lateinit var staffSkillsGrid: GridPane
    @FXML
    private lateinit var equipmentGrid: GridPane
    @FXML
    private lateinit var featureGrid: GridPane
    @FXML
    private lateinit var typeComboBox: ComboBox<FacilityType>
    @FXML
    private lateinit var statusComboBox: ComboBox<CaseStatus>
    @FXML
    private lateinit var assignedFacComboBox: ComboBox<String?>
    
    
    
    
    
    
    
    
    @FXML
    private fun handleSave() {
        println("save")
    }
    @FXML
    private fun handleDel() {
        println("del")
    }
    @FXML
    private fun handleClear() {
        println("clear")
    }
}