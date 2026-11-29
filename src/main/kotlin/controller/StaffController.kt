package controller

import domain.Staff
import domain.enums.Availability
import domain.enums.StaffRole
import domain.enums.StaffSkills
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.layout.GridPane
import service.StaffService


class StaffController(
    private val service: StaffService
) {

    private val staffsItems = FXCollections.observableArrayList<Staff>()

    //    table
    @FXML
    private lateinit var staffTable: TableView<Staff>

    @FXML
    private lateinit var staffIdColumn: TableColumn<Staff, String>

    @FXML
    private lateinit var nameColumn: TableColumn<Staff, String>

    @FXML
    private lateinit var roleColumn: TableColumn<Staff, String>

    @FXML
    private lateinit var qualificationsColumn: TableColumn<Staff, String>

    @FXML
    private lateinit var availabilityColumn: TableColumn<Staff, String>

    //   main grid
    @FXML
    private lateinit var staffIdField: TextField

    @FXML
    private lateinit var nameField: TextField

    @FXML
    private lateinit var roleComboBox: ComboBox<StaffRole>

    @FXML
    private lateinit var availabilityComboBox: ComboBox<Availability>

    //    skills grid
    @FXML
    private lateinit var skillsGrid: GridPane

    @FXML
    fun initialize() {
        roleComboBox.items.setAll(
            StaffRole.entries
        )
        availabilityComboBox.items.setAll(
            Availability.entries
        )
        availabilityComboBox.value = Availability.entries.first()

        setupTable()
        loadAllItems()

//        listener
        staffTable.selectionModel.selectedItemProperty().addListener { _, _, selectedValue ->

            if (selectedValue != null) {
                loadToForm(selectedValue)
            }
        }
    }

    private fun loadAllItems() {
        staffsItems.setAll(service.getAllItems())
    }

    private fun formatReference(id: Int): String {
        return "St-${id.toString().padStart(3, '0')}"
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
        staffIdColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(formatReference(cell.value.staffId))
        }

        nameColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.name)
        }
        roleColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.role.toString())
        }
//        qualificationsColumn.cellValueFactory{ cell ->
//            ReadOnlyStringWrapper(cell.value.skills)
//        }
        availabilityColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.availability.toString())
        }
        staffTable.items = staffsItems
    }

    private fun loadToForm(staff: Staff) {
        staffIdField.text = formatReference(staff.staffId)
        nameField.text = staff.name
        roleComboBox.value = staff.role
        availabilityComboBox.value = staff.availability
        loadCheckBox(skillsGrid, staff.skills)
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
            val selectStaff = staffTable.selectionModel.selectedItem

            if (selectStaff == null) {
                showError("No staff member selected", "Please select staff member first")
                return
            }

            val confirmed = checkAction(
                "Delete Facility",
                "Delete ${formatReference(selectStaff.staffId)}?",
                "Are you sure you want to delete?"
            )

            if (!confirmed) return

            service.deleteById(selectStaff.staffId)

            staffsItems.remove(selectStaff)
            handleClear()

            showInfo("Deleted", "Staff member deleted successfully")

        } catch (e: IllegalArgumentException) {
            showError("Delete failed", e.message ?: "Staff member could not be found")
        }

    }

    @FXML
    private fun handleClear() {
        println("clear")

        staffTable.selectionModel.clearSelection()
        nameField.clear()
        roleComboBox.value = null
        availabilityComboBox.value = Availability.entries.first()
        staffIdField.clear()
        clearCheckBox(skillsGrid)
    }

    @FXML
    private fun handleSave() {
        println("save")

        try {

            val role = roleComboBox.value ?: throw IllegalArgumentException("Please select a role")

            val availability =
                availabilityComboBox.value ?: throw IllegalArgumentException("Please select a availability")


            val selectStaff = staffTable.selectionModel.selectedItem

            if (selectStaff == null) {
                val newMember = service.create(
                    name = nameField.text,
                    role = role,
                    skills = getSelectedCheckboxes<StaffSkills>(skillsGrid),
                    availability = availability,

                    )
                staffsItems.add(newMember)

                staffIdField.text = formatReference(newMember.staffId)
                staffTable.selectionModel.select(newMember)

                showInfo("Saved", "Facility created successfully")
            } else {
                val confirmed = checkAction(
                "Update Staff",
                "Update ${formatReference(selectStaff.staffId)}?",
                "Are you sure you want to update?"
            )

                if (!confirmed) return
                val updateStaff = service.update(
                    staffId = selectStaff.staffId,
                    name = nameField.text,
                    role = role,
                    skills = getSelectedCheckboxes<StaffSkills>(skillsGrid),
                    availability = availability,
                )

                staffTable.refresh()

                staffIdField.text = formatReference(updateStaff.staffId)

                showInfo("Updated", "Staff member ${updateStaff.name} updated successfully")
            }


        } catch (e: IllegalArgumentException) {
            showError("Error!", e.message ?: "Invalid Data")
        }
    }
}