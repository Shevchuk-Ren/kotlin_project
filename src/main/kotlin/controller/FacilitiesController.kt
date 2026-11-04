package controller


import domain.Facility
import domain.enums.Availability
import domain.enums.FacilityType
import domain.enums.Locations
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
            Availability.values
        )
        capacitySpinner.valueFactory = SpinnerValueFactory.IntegerSpinnerValueFactory(0, 500, 0)

//        prepared values for table

//        add listener for loading to form selected facility
        facilitiesTable.selectionModel.selectedItemProperty().addListener { _, _, selectedValue ->

            if (selectedValue != null) {
                loadToForm(selectedValue)
            }
        }

    }

    private fun formatCaseReference(id: Int): String {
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


    @FXML
    private fun handleDel() {
        println("delete")
    }

    @FXML
    private fun handleClear() {
        println("clear")
    }

    @FXML
    private fun handleSave() {
        println("save")
    }
}