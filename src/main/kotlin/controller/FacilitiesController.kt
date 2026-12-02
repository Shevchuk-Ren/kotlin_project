package controller


import domain.Facility
import domain.enums.*
import javafx.beans.property.ReadOnlyObjectWrapper
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.layout.GridPane
import service.FacilityService

class FacilitiesController(
    private val service: FacilityService
) {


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
        availabilitiesComboBox.value = Availability.entries.first()

        capacitySpinner.valueFactory = SpinnerValueFactory.IntegerSpinnerValueFactory(0, 500, 0)

//        prepared values for table
        setupTable()
//load facilities
        loadFacilities()

//        add listener for loading to form selected facility
        facilitiesTable.selectionModel.selectedItemProperty().addListener { _, _, selectedValue ->

            if (selectedValue != null) {
                loadToForm(selectedValue)
            }
        }

    }

    private fun loadFacilities() {
        facItems.setAll(service.getAllItems())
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
        facIdField.text = formatReference(facility.facilityId)
        facNameField.text = facility.name
        locationComboBox.value = facility.location
        capacitySpinner.valueFactory.value = facility.capacity
        typeComboBox.value = facility.types
        availabilitiesComboBox.value = facility.availability
        loadCheckBox(facSpeciesGrid, facility.suitableSpecies)
        loadCheckBox(featureGrid, facility.features)
    }

    private fun clearCheckBox(grid: GridPane) {
        grid.children.filterIsInstance<CheckBox>().forEach { it.isSelected = false }
    }

    //    generics
    private inline fun <reified T : Enum<T>> getSelectedCheckboxes(
        grid: GridPane
    ): Set<T> {
        val item = grid.children
            .filterIsInstance<CheckBox>()
            .filter { it.isSelected }
            .map { enumValueOf<T>(it.userData as String) }
            .toSet()
        println(item)
        return item
    }

    private fun <T : Enum<T>> loadCheckBox(grid: GridPane, values: Set<T>) {
        val selectedValues = values.map { it.name }.toSet()
        grid.children.filterIsInstance<CheckBox>().forEach { checkbox ->
            checkbox.isSelected = checkbox.userData in selectedValues
        }
    }


    @FXML
    private fun handleDel() {
        println("delete")
        try {
            val selectFac = facilitiesTable.selectionModel.selectedItem

            if (selectFac == null) {
                showError("No facility selected", "Please select facility first")
                return
            }

            val confirmed = checkAction(
                "Delete Facility",
                "Delete ${formatReference(selectFac.facilityId)}?",
                "Are you sure you want to delete?"
            )

            if (!confirmed) return

            service.deleteById(selectFac.facilityId)

            facItems.remove(selectFac)
            handleClear()

            showInfo("Deleted", "Facility deleted successfully")

        } catch (e: IllegalArgumentException) {
            showError("Delete failed", e.message ?: "Facility could not be found")
        }
    }

    @FXML
    private fun handleClear() {
        println("clear")

        facilitiesTable.selectionModel.clearSelection()
        locationComboBox.value = null
        facNameField.clear()
        typeComboBox.value = null
        availabilitiesComboBox.value = Availability.entries.first()
        capacitySpinner.valueFactory.value = 0
        facIdField.clear()
        clearCheckBox(facSpeciesGrid)
        clearCheckBox(featureGrid)
    }

    @FXML
    private fun handleSave() {
        println("save")

        try {
            val location = locationComboBox.value ?: throw IllegalArgumentException("Please select a location")

            val type = typeComboBox.value ?: throw IllegalArgumentException("Please select type of facilities")

            val availability =
                availabilitiesComboBox.value ?: throw IllegalArgumentException("Please select a availability")


            val selectFac = facilitiesTable.selectionModel.selectedItem

            if (selectFac == null) {
                val newFacility = service.create(
                    name = facNameField.text,
                    types = type,
                    location = location,
                    capacity = capacitySpinner.value,
                    suitableSpecies = getSelectedCheckboxes<Animals>(facSpeciesGrid),
                    features = getSelectedCheckboxes<FacilityFeature>(featureGrid),
                    availability = availability,

                    )
                facItems.add(newFacility)

                facIdField.text = formatReference(newFacility.facilityId)
                facilitiesTable.selectionModel.select(newFacility)

                showInfo("Saved", "Facility created successfully")
            } else {
                val confirmed = checkAction(
                    "Update Facility",
                    "Update ${formatReference(selectFac.facilityId)}?",
                    "Are you sure you want to update?"
                )

                if (!confirmed) return
                val updateFac = service.update(
                    facilityId = selectFac.facilityId,
                    name = facNameField.text,
                    types = type,
                    location = location,
                    capacity = capacitySpinner.value,
                    suitableSpecies = getSelectedCheckboxes<Animals>(facSpeciesGrid),
                    features = getSelectedCheckboxes<FacilityFeature>(featureGrid),
                    availability = availability,
                )

                facilitiesTable.refresh()

                facIdField.text = formatReference(updateFac.facilityId)

                showInfo("Updated", "Facility updated successfully")
            }


        } catch (e: IllegalArgumentException) {
            showError("Error!", e.message ?: "Invalid Data")
        }
    }

}