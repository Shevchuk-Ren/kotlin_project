
package controller

import domain.Staff
import domain.StaffAvailability
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.util.StringConverter
import service.StaffAvailabilityService
import service.StaffService
import java.time.LocalTime

class CarePlanController(
    private val availabilityService: StaffAvailabilityService,
    private val staffService: StaffService
) {

    private val availabilityItems =
        FXCollections.observableArrayList<StaffAvailability>()

    // Staff Availability table

    @FXML
    private lateinit var availabilityTable:
        TableView<StaffAvailability>

    @FXML
    private lateinit var staffColumn:
        TableColumn<StaffAvailability, String>

    @FXML
    private lateinit var dateColumn:
        TableColumn<StaffAvailability, String>

    @FXML
    private lateinit var startColumn:
        TableColumn<StaffAvailability, String>

    @FXML
    private lateinit var endColumn:
        TableColumn<StaffAvailability, String>

    // Staff Availability form

    @FXML
    private lateinit var staffComboBox: ComboBox<Staff>

    @FXML
    private lateinit var datePicker: DatePicker

    @FXML
    private lateinit var startComboBox: ComboBox<LocalTime>

    @FXML
    private lateinit var endComboBox: ComboBox<LocalTime>

    @FXML
    fun initialize() {

        staffComboBox.converter =
            object : StringConverter<Staff>() {

                override fun toString(staff: Staff?): String {
                    return if (staff == null) {
                        ""
                    } else {
                        "${staff.staffId} - ${staff.name}"
                    }
                }

                override fun fromString(value: String?): Staff? {
                    return null
                }
            }

        val times = (0..47).map {
            LocalTime.of(it / 2, (it % 2) * 30)
        }

        startComboBox.items.setAll(times)
        endComboBox.items.setAll(times)

        staffComboBox.setOnShowing {
            loadStaff()
        }

        loadStaff()
        setupAvailabilityTable()
        loadAvailability()

        availabilityTable.selectionModel
            .selectedItemProperty()
            .addListener { _, _, selected ->

                if (selected != null) {
                    loadAvailabilityToForm(selected)
                }
            }
    }

    private fun loadStaff() {
        val selectedId = staffComboBox.value?.staffId

        val staff = staffService.getAllItems()

        staffComboBox.items.setAll(staff)
        staffComboBox.value =
            staff.find { it.staffId == selectedId }
    }

    private fun setupAvailabilityTable() {

        staffColumn.setCellValueFactory { cell ->
            val staff = staffService.getById(
                cell.value.staffId
            )

            ReadOnlyStringWrapper(
                staff?.name ?: "Unknown Staff"
            )
        }

        dateColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                cell.value.date.toString()
            )
        }

        startColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                cell.value.startTime.toString()
            )
        }

        endColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                cell.value.endTime.toString()
            )
        }

        availabilityTable.items = availabilityItems
    }

    private fun loadAvailability() {
        availabilityItems.setAll(
            availabilityService.getAllItems()
        )
    }

    private fun loadAvailabilityToForm(
        availability: StaffAvailability
    ) {
        loadStaff()

        staffComboBox.value = staffComboBox.items.find {
            it.staffId == availability.staffId
        }

        datePicker.value = availability.date
        startComboBox.value = availability.startTime
        endComboBox.value = availability.endTime
    }

    @FXML
    private fun handleAvailabilitySave() {
        try {
            val staff = staffComboBox.value
                ?: throw IllegalArgumentException(
                    "Please select a staff member"
                )

            val date = datePicker.value
                ?: throw IllegalArgumentException(
                    "Please select a date"
                )

            val start = startComboBox.value
                ?: throw IllegalArgumentException(
                    "Please select start time"
                )

            val end = endComboBox.value
                ?: throw IllegalArgumentException(
                    "Please select end time"
                )

            val selected =
                availabilityTable.selectionModel.selectedItem

            if (selected == null) {

                availabilityService.create(
                    staffId = staff.staffId,
                    date = date,
                    startTime = start,
                    endTime = end
                )

                showInfo(
                    "Saved",
                    "Staff availability created successfully"
                )

            } else {

                if (!checkAction(
                        "Update Staff Availability",
                        "Update selected availability?",
                        "Are you sure you want to update?"
                    )
                ) return

                availabilityService.update(
                    availabilityId = selected.availabilityId,
                    staffId = staff.staffId,
                    date = date,
                    startTime = start,
                    endTime = end
                )

                showInfo(
                    "Updated",
                    "Staff availability updated successfully"
                )
            }

            loadAvailability()
            handleAvailabilityClear()

        } catch (e: IllegalArgumentException) {
            showError(
                "Staff Availability",
                e.message ?: "Invalid data"
            )
        }
    }

    @FXML
    private fun handleAvailabilityDelete() {
        try {
            val selected =
                availabilityTable.selectionModel.selectedItem
                    ?: throw IllegalArgumentException(
                        "Please select an availability record first"
                    )

            if (!checkAction(
                    "Delete Staff Availability",
                    "Delete selected availability?",
                    "Are you sure you want to delete?"
                )
            ) return

            availabilityService.deleteById(
                selected.availabilityId
            )

            loadAvailability()
            handleAvailabilityClear()

            showInfo(
                "Deleted",
                "Staff availability deleted successfully"
            )

        } catch (e: IllegalArgumentException) {
            showError(
                "Delete Failed",
                e.message ?: "Cannot delete record"
            )
        }
    }

    @FXML
    private fun handleAvailabilityClear() {
        availabilityTable.selectionModel.clearSelection()

        staffComboBox.value = null
        datePicker.value = null
        startComboBox.value = null
        endComboBox.value = null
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

    private fun checkAction(
        title: String,
        header: String,
        message: String
    ): Boolean {

        val confirmation =
            Alert(Alert.AlertType.CONFIRMATION).apply {
                this.title = title
                headerText = header
                contentText = message
            }

        return confirmation.showAndWait()
            .filter { it == ButtonType.OK }
            .isPresent
    }
}
