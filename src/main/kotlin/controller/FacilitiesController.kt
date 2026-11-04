package controller


import domain.Facility
import domain.enums.Availability
import domain.enums.FacilityType
import domain.enums.Locations
import javafx.beans.property.ReadOnlyObjectWrapper
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.layout.GridPane
import repository.FacilityRepository
import service.FacilityService

class FacilitiesController {
    private val repository = FacilityRepository()
    private val service = FacilityService(repository)

    private val facItems = FXCollections.observableArrayList<Facility>()

    init {}

    //    table
    @FXML
    private lateinit var facilitiesTable: TableView<Facility>

    //    table column
    @FXML
    private lateinit var facIdColumn: TableColumn<Facility, String>

    @FXML
    private lateinit var nameColumn: TableColumn<Facility, String>

    @FXML
    private lateinit var locationColumn: TableColumn<Facility, String>

    @FXML
    private lateinit var capacityColumn: TableColumn<Facility, Int>

    @FXML
    private lateinit var statusColumn: TableColumn<Facility, String>

    //    grid fields
    @FXML
    private lateinit var facIdField: TextField

    @FXML
    private lateinit var facNameField: TextField

    @FXML
    private lateinit var locationComboBox: ComboBox<Locations>

    @FXML
    private lateinit var capacitySpinner: Spinner<Int>

    @FXML
    private lateinit var typeComboBox: ComboBox<FacilityType>

    @FXML
    private lateinit var availabilitiesComboBox: ComboBox<Availability>

    @FXML
    private lateinit var facSpeciesGrid: GridPane

    @FXML
    private lateinit var featureGrid: GridPane

    @FXML
    fun initialize() {

//        prepared values
        locationComboBox.items.setAll(
            Locations.entries
        )
        typeComboBox.items.setAll(
            FacilityType.entries
        )
        availabilitiesComboBox.items.setAll(
            Availability.entries
        )
        capacitySpinner.valueFactory = SpinnerValueFactory.IntegerSpinnerValueFactory(0, 500, 0)

//        prepared values for table
        setupTable()

//        add listener for loading to form selected facility
        facilitiesTable.selectionModel.selectedItemProperty().addListener { _, _, selectedValue ->

            if (selectedValue != null) {
                loadToForm(selectedValue)
            }
        }

    }

    private fun formatReference(id: Int): String {
        return "Fc-${id.toString().padStart(3, '0')}"
    }

    private fun showInfo(title: String, message: String) {
        Alert(Alert.AlertType.INFORMATION).apply {
            this.title = title
            headerText = null
            contentText = message
        }.showAndWait()
    }

    private fun showError(title: String, message: String) {
        Alert(Alert.AlertType.INFORMATION).apply {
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
        facIdColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(formatReference(cell.value.facilityId))
        }
        nameColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.name)
        }
        locationColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.location.toString())
        }

        capacityColumn.setCellValueFactory { cell ->
            ReadOnlyObjectWrapper(cell.value.capacity)
        }
        statusColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.availability.toString())
        }

        facilitiesTable.items = facItems
    }

    private fun loadToForm(facility: Facility) {
//        notice: add grid for species and features
        facIdField.text = formatCaseReference(facility.facilityId)
        facNameField.text = facility.name
        locationComboBox.value = facility.location
        capacitySpinner.valueFactory.value = facility.capacity
        typeComboBox.value = facility.types
        availabilitiesComboBox.value = facility.availability
    }

    private fun clearCheckBox(grid: GridPane) {
        grid.children.filterIsInstance<CheckBox>().forEach { it.isSelected = false }
    }


    @FXML
    private fun handleDel() {
        println("delete")
    }

    @FXML
    private fun handleClear() {
        println("clear")

        facilitiesTable.selectionModel.clearSelection()
        locationComboBox.value = null
        facNameField.clear()
        typeComboBox.value = null
        availabilitiesComboBox.value = null
        capacitySpinner.valueFactory.value = 0
        facIdField.clear()
        clearCheckBox(facSpeciesGrid)
        clearCheckBox(featureGrid)
    }

    @FXML
    private fun handleSave() {
        println("save")
    }
}