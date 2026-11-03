package controller

import domain.Equipment
import domain.enums.Locations
import domain.enums.EquipmentType
import domain.enums.CaseCare
import domain.enums.Availability
import repository.EquipmentRepository
import service.EquipmentService

import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.collections.FXCollections
import javafx.beans.property.ReadOnlyObjectWrapper
import javafx.beans.property.ReadOnlyStringWrapper

class EquipmentController {
    private val repository = EquipmentRepository()
    private val service = EquipmentService(repository)
    
    // table
    private val equipItems = FXCollections.observableArrayList<Equipment>()

    @FXML
    private lateinit var equipmentTable: TableView<Equipment>

    @FXML
    private lateinit var eqIdColumn: TableColumn<Equipment, String>

    @FXML
    private lateinit var typeColumn: TableColumn<Equipment, String>
    
    @FXML
    private lateinit var locationColumn: TableColumn<Equipment, String>

    @FXML
    private lateinit var quantityColumn: TableColumn<Equipment, Int>

    @FXML
    private lateinit var availabilityColumn: TableColumn<Equipment, String>

    // grid
    @FXML
    private lateinit var eqIdField: TextField
    
    @FXML
    private lateinit var typeComboBox: ComboBox<EquipmentType>
    
    @FXML
    private lateinit var locationComboBox: ComboBox<Locations>
    
    @FXML
    private lateinit var quantitySpinner: Spinner<Int>
    
    @FXML
    private lateinit var availabilitiesComboBox: ComboBox<Availability>
    
    @FXML
    private fun initialize() {
        typeComboBox.items.setAll(
            EquipmentType.entries
        )
        
        typeComboBox.value = EquipmentType.entries.first()
        
        locationComboBox.items.setAll(
            Locations.entries
        )
        
        locationComboBox.value = Locations.entries.first()
        
        availabilitiesComboBox.items.setAll(
            Availability.entries
        )
        
        availabilitiesComboBox.value = Availability.entries.first()
        
        
        quantitySpinner.valueFactory = 
            SpinnerValueFactory.IntegerSpinnerValueFactory(
                0,
                1000,
                0
            )
        setupTable()

        equipmentTable.selectionModel.selectedItemProperty().addListener {
            _, _, selectedCase ->

            if(selectedCase != null) {
                loadEquipToForm(selectedCase)
            }
        }
    }
// formatter
    private fun formatReference(id: Int): String {
        return "Eq-${id.toString().padStart(3, '0')}"
    }

// alerts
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
        
        return confirmation.showAndWait().filter { it == ButtonType.OK}.isPresent
    }

// setup for table
    private fun setupTable() {
        eqIdColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(formatReference(cell.value.equipmentId))}
            
        typeColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.type.toString())}
            
        locationColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.location.toString())}
        
        quantityColumn.setCellValueFactory { cell ->
            ReadOnlyObjectWrapper(cell.value.quantity)}
            
        availabilityColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.availability.toString())}
        
        equipmentTable.items = equipItems
    }
    
// load case
    private fun loadEquipToForm(equipment: Equipment) {
        
        eqIdField.text = formatReference(equipment.equipmentId)
        typeComboBox.value = equipment.type
        locationComboBox.value = equipment.location
        quantitySpinner.valueFactory.value = equipment.quantity
        availabilitiesComboBox.value = equipment.availability
    }
    @FXML
    private fun handleDel() {
        println("delete")
        
        try {
            val selectEq = equipmentTable.selectionModel.selectedItem

            if(selectEq == null) {
                showError("No equipment selected", "Please select equipment")
                return
            }

            val confirmed = checkAction("Delete Equipment", "Delete ${formatReference(selectEq.equipmentId)}?", "Are you sure you want to delete?")

            if(!confirmed) return

            service.deleteEquipmentById(selectEq.equipmentId)

            equipItems.remove(selectEq)
            handleClear()

            showInfo("Deleted", "Equipment deleted successfully")
            
        } catch(e: IllegalArgumentException) {
            showError("Delete failed", e.message ?: "Equipment could not be found")
        }
    }
    @FXML
    private fun handleClear() {
        equipmentTable.selectionModel.clearSelection()
        
        eqIdField.clear()
        typeComboBox.value = EquipmentType.entries.first()
        locationComboBox.value = Locations.entries.first()
        quantitySpinner.valueFactory.value = 0
        availabilitiesComboBox.value = Availability.entries.first()
    }
    
    @FXML
    private fun handleSave() {
        println("save")
        
        try {

            println("Save cleacked")
            val selectEq = equipmentTable.selectionModel.selectedItem

            if(selectEq == null) {
                val newEquipment = service.createEquipment(
                    type = typeComboBox.value,
                    location = locationComboBox.value,
                    quantity = quantitySpinner.value,
                    availability = availabilitiesComboBox.value,
                    
        )
            equipItems.add(newEquipment)

            eqIdField.text = formatReference(newEquipment.equipmentId)
            equipmentTable.selectionModel.select(newEquipment)

            showInfo("Saved", "Equipment created successfully")
            } else {
                val updateEq = service.updateEquipment(
                    equipmentId = selectEq.equipmentId,
                    type = typeComboBox.value,
                    location = locationComboBox.value,
                    quantity = quantitySpinner.value,
                    availability = availabilitiesComboBox.value
                )

                equipmentTable.refresh()

                eqIdField.text = formatReference(updateEq.equipmentId)

                showInfo("Updated", "Equipment updated successfully")
            }
     

        

        } catch (e: IllegalArgumentException) {
        showError("Error!", e.message ?: "Invalid Data")
    }
    }
}