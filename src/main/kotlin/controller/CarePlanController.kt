package controller

import domain.Staff
import domain.StaffAvailability
import domain.enums.CaseCare
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.util.StringConverter
import model.AnimalCareRow
import model.CareActivityInput
import model.CarePlanGenerationResult
import model.ScheduledCareActivity
import orchestrator.AnimalCaseOrchestrator
import orchestrator.CarePlanOrchestrator
import service.StaffAvailabilityService
import service.StaffService
import java.time.LocalDate
import java.time.LocalTime

class CarePlanController(
    private val availabilityService: StaffAvailabilityService,
    private val staffService: StaffService,
    private val animalCaseOrchestrator: AnimalCaseOrchestrator,
    private val carePlanOrchestrator: CarePlanOrchestrator
) {

    private val availabilityItems =
        FXCollections.observableArrayList<StaffAvailability>()
    private val activityItems =
        FXCollections.observableArrayList<CareActivityInput>()

    private var nextActivityId = 1

    private val scheduleItems =
        FXCollections.observableArrayList<ScheduledCareActivity>()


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


    @FXML
    private lateinit var activityTable:
            TableView<CareActivityInput>

    @FXML
    private lateinit var activityAnimalColumn:
            TableColumn<CareActivityInput, String>

    @FXML
    private lateinit var activityTypeColumn:
            TableColumn<CareActivityInput, String>

    @FXML
    private lateinit var activityDurationColumn:
            TableColumn<CareActivityInput, String>

    @FXML
    private lateinit var activityWindowColumn:
            TableColumn<CareActivityInput, String>

    @FXML
    private lateinit var activityDependencyColumn:
            TableColumn<CareActivityInput, String>


    @FXML
    private lateinit var scheduleStartColumn:
            TableColumn<ScheduledCareActivity, String>

    @FXML
    private lateinit var scheduleEndColumn:
            TableColumn<ScheduledCareActivity, String>

    @FXML
    private lateinit var scheduleAnimalColumn:
            TableColumn<ScheduledCareActivity, String>

    @FXML
    private lateinit var scheduleActivityColumn:
            TableColumn<ScheduledCareActivity, String>

    @FXML
    private lateinit var scheduleStaffColumn:
            TableColumn<ScheduledCareActivity, String>

    @FXML
    private lateinit var scheduleFacilityColumn:
            TableColumn<ScheduledCareActivity, String>

    @FXML
    private lateinit var scheduleEquipmentColumn:
            TableColumn<ScheduledCareActivity, String>

    @FXML
    private lateinit var dependsOnComboBox:
            ComboBox<CareActivityInput>

    @FXML
    private lateinit var generationStatusLabel: Label


    @FXML
    private lateinit var scheduleTable:
            TableView<ScheduledCareActivity>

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
    private lateinit var animalComboBox: ComboBox<AnimalCareRow>

    @FXML
    private lateinit var activityComboBox: ComboBox<CaseCare>


    @FXML
    private lateinit var planningDatePicker: DatePicker

    @FXML
    private lateinit var durationSpinner: Spinner<Int>

    @FXML
    private lateinit var earliestStartComboBox: ComboBox<LocalTime>

    @FXML
    private lateinit var latestEndComboBox: ComboBox<LocalTime>

    @FXML
    private lateinit var savedPlanDatePicker: DatePicker

    private var generatedResult: CarePlanGenerationResult? = null
    private var generatedDate: LocalDate? = null
    private var generatedActivities: List<CareActivityInput> = emptyList()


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
        earliestStartComboBox.items.setAll(times)
        latestEndComboBox.items.setAll(times)

        durationSpinner.valueFactory =
            SpinnerValueFactory.IntegerSpinnerValueFactory(
                5,
                480,
                30,
                5
            )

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

        loadAnimals()

        animalComboBox.valueProperty().addListener { _, _, _ ->
            loadCareRequirements()
        }

        animalComboBox.setOnShowing {
            loadAnimals()
        }

        setupActivityTable()

        activityTable.selectionModel
            .selectedItemProperty()
            .addListener { _, _, selected ->
                if (selected != null) {
                    loadActivityToForm(selected)
                }
            }

        animalComboBox.valueProperty()
            .addListener { _, _, _ ->
                loadDependencies()
            }

        setupScheduleTable()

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


    private fun setupActivityTable() {

        activityAnimalColumn.setCellValueFactory { cell ->
            val animalId = cell.value.animalId

            val animal = animalCaseOrchestrator
                .getAllAnimalCaseItems()
                .find { it.animal.animalId == animalId }

            ReadOnlyStringWrapper(
                animal?.toString() ?: "AC-$animalId"
            )
        }

        activityTypeColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                cell.value.activityType.toString()
            )
        }

        activityDurationColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                "${cell.value.durationMinutes} min"
            )
        }

        activityWindowColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                "${cell.value.earliestStart} - ${cell.value.latestEnd}"
            )
        }

        activityDependencyColumn.setCellValueFactory { cell ->
            val dependencyId = cell.value.dependsOnActivityId

            ReadOnlyStringWrapper(
                dependencyId?.let { "Activity #$it" } ?: "None"
            )
        }

        activityTable.items = activityItems
    }


    private fun setupScheduleTable() {

        scheduleStartColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.startTime.toString())
        }

        scheduleEndColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.endTime.toString())
        }

        scheduleAnimalColumn.setCellValueFactory { cell ->
            val animalId = cell.value.animalId

            val animal = animalCaseOrchestrator
                .getAllAnimalCaseItems()
                .find { it.animal.animalId == animalId }

            ReadOnlyStringWrapper(
                animal?.toString() ?: "AC-$animalId"
            )
        }

        scheduleActivityColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                cell.value.activityType.toString()
            )
        }

        scheduleStaffColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                carePlanOrchestrator.getStaffNames(
                    cell.value.staffIds
                )
            )
        }

        scheduleFacilityColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                carePlanOrchestrator.getFacilityName(
                    cell.value.facilityId
                )
            )
        }

        scheduleEquipmentColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(
                carePlanOrchestrator.getEquipmentNames(
                    cell.value.equipmentIds
                )
            )
        }

        scheduleTable.items = scheduleItems
    }


    private fun loadAvailability() {
        availabilityItems.setAll(
            availabilityService.getAllItems()
        )
    }

    private fun loadAnimals() {
        val selectedAnimalId = animalComboBox.value?.animal?.animalId
        val animals = animalCaseOrchestrator.getAllAnimalCaseItems()

        animalComboBox.items.setAll(animals)
        animalComboBox.value = animals.find { it.animal.animalId == selectedAnimalId }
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

    private fun loadCareRequirements() {
        val selectedAnimal = animalComboBox.value
        val requirements = selectedAnimal?.resources?.requirements.orEmpty().sortedBy { it.displayName }

        activityComboBox.items.setAll(requirements)
        activityComboBox.value = null
    }


    private fun loadDependencies() {
        val animalId = animalComboBox.value?.animal?.animalId
        val selectedActivity =
            activityTable.selectionModel.selectedItem

        val dependencies = activityItems.filter { activity ->
            activity.animalId == animalId &&
                    (
                            selectedActivity == null ||
                                    activity.activityId < selectedActivity.activityId
                            )
        }

        dependsOnComboBox.items.setAll(dependencies)

        dependsOnComboBox.value =
            dependencies.find {
                it.activityId ==
                        dependsOnComboBox.value?.activityId
            }
    }


    private fun loadActivityToForm(
        activity: CareActivityInput
    ) {
        loadAnimals()

        animalComboBox.value =
            animalComboBox.items.find {
                it.animal.animalId == activity.animalId
            }

        loadCareRequirements()

        activityComboBox.value = activity.activityType
        durationSpinner.valueFactory.value =
            activity.durationMinutes

        earliestStartComboBox.value = activity.earliestStart
        latestEndComboBox.value = activity.latestEnd

        loadDependencies()

        dependsOnComboBox.value =
            dependsOnComboBox.items.find {
                it.activityId == activity.dependsOnActivityId
            }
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


    @FXML
    private fun handleActivitySave() {
        try {
            val animal = animalComboBox.value
                ?: throw IllegalArgumentException(
                    "Please select an animal"
                )

            val activityType = activityComboBox.value
                ?: throw IllegalArgumentException(
                    "Please select a care requirement"
                )

            val date = planningDatePicker.value
                ?: throw IllegalArgumentException(
                    "Please select planning date"
                )

            val duration = durationSpinner.value

            val earliest = earliestStartComboBox.value
                ?: throw IllegalArgumentException(
                    "Please select earliest start"
                )

            val latest = latestEndComboBox.value
                ?: throw IllegalArgumentException(
                    "Please select latest end"
                )

            require(
                java.time.Duration.between(
                    earliest,
                    latest
                ).toMinutes() >= duration
            ) {
                "Activity duration exceeds the time window"
            }

            val selected =
                activityTable.selectionModel.selectedItem

            val dependencyId =
                dependsOnComboBox.value?.activityId

            val newActivity = CareActivityInput(
                activityId = selected?.activityId
                    ?: nextActivityId,
                animalId = animal.animal.animalId,
                activityType = activityType,
                durationMinutes = duration,
                earliestStart = earliest,
                latestEnd = latest,
                dependsOnActivityId = dependencyId
            )

            if (selected == null) {

                activityItems.add(newActivity)
                nextActivityId++

                showInfo(
                    "Saved",
                    "Care activity added to daily plan"
                )

            } else {

                if (!checkAction(
                        "Update Care Activity",
                        "Update selected activity?",
                        "Are you sure you want to update?"
                    )
                ) return

                val index = activityItems.indexOf(selected)

                activityItems[index] = newActivity

                showInfo(
                    "Updated",
                    "Care activity updated successfully"
                )
            }

            planningDatePicker.isDisable = true

            handleActivityClear()

        } catch (e: IllegalArgumentException) {
            showError(
                "Care Activity",
                e.message ?: "Invalid data"
            )
        }
    }

    @FXML
    private fun handleActivityDelete() {
        try {
            val selected =
                activityTable.selectionModel.selectedItem
                    ?: throw IllegalArgumentException(
                        "Please select an activity first"
                    )

            val hasDependents = activityItems.any {
                it.dependsOnActivityId == selected.activityId
            }

            require(!hasDependents) {
                "Another activity depends on this one. " +
                        "Remove the dependency first."
            }

            if (!checkAction(
                    "Delete Care Activity",
                    "Delete selected activity?",
                    "Are you sure you want to delete?"
                )
            ) return

            activityItems.remove(selected)

            planningDatePicker.isDisable =
                activityItems.isNotEmpty()

            handleActivityClear()

            showInfo(
                "Deleted",
                "Care activity removed successfully"
            )

        } catch (e: IllegalArgumentException) {
            showError(
                "Delete Failed",
                e.message ?: "Cannot delete activity"
            )
        }
    }


    @FXML
    private fun handleActivityClear() {
        activityTable.selectionModel.clearSelection()

        animalComboBox.value = null
        activityComboBox.value = null

        durationSpinner.valueFactory.value = 30

        earliestStartComboBox.value = null
        latestEndComboBox.value = null

        dependsOnComboBox.value = null
        dependsOnComboBox.items.clear()
    }

    @FXML
    private fun handleGenerateCarePlan() {
        try {
            val date = planningDatePicker.value
                ?: throw IllegalArgumentException(
                    "Please select a planning date"
                )

            require(activityItems.isNotEmpty()) {
                "Please add care activities first"
            }

            val result = carePlanOrchestrator.generateCarePlan(
                date = date,
                activities = activityItems.toList()
            )

            generatedResult = result
            generatedDate = date
            generatedActivities = activityItems.toList()

            scheduleItems.setAll(result.scheduled)

            val scheduledCount = result.scheduled.size
            val totalCount = activityItems.size

            if (result.isComplete) {
                generationStatusLabel.text =
                    "Care plan generated: $scheduledCount/$totalCount activities scheduled"

                showInfo(
                    "Care Plan",
                    "Care plan generated successfully"
                )
            } else {
                val unscheduledDetails = result.unscheduledActivityIds
                    .joinToString("\n") { id ->
                        formatUnscheduledActivity(id)
                    }

                generationStatusLabel.text =
                    "Partial plan: $scheduledCount/$totalCount activities scheduled"

                showError(
                    "Incomplete Care Plan",
                    "The following activities could not be scheduled:\n\n" +
                            unscheduledDetails +
                            "\n\nCheck staff availability, time windows and resource requirements."
                )
            }

        } catch (e: Exception) {
            // Unwrap errors produced by Java Reflection.
            var cause: Throwable = e

            while (cause.cause != null) {
                cause = cause.cause!!
            }

            showError(
                "Care Plan Generation",
                cause.message ?: "Unable to generate care plan"
            )
        }
    }


    private fun formatUnscheduledActivity(activityId: Int): String {
        val activity = activityItems.find {
            it.activityId == activityId
        } ?: return "Unknown Activity #$activityId"

        val animal = animalCaseOrchestrator
            .getAllAnimalCaseItems()
            .find { it.animal.animalId == activity.animalId }

        val animalName = animal?.toString()
            ?: "Animal #${activity.animalId}"

        return "$animalName - ${activity.activityType} - " +
                "${activity.earliestStart}–${activity.latestEnd} " +
                "(${activity.durationMinutes} min)"
    }


    @FXML
    private fun handleSaveCarePlan() {
        try {
            val result = generatedResult
                ?: throw IllegalArgumentException(
                    "Please generate a care plan first"
                )

            val date = generatedDate
                ?: throw IllegalArgumentException(
                    "Planning date is missing"
                )

            require(result.isComplete) {
                "Only complete care plans can be saved"
            }

            require(
                planningDatePicker.value == date &&
                        activityItems.toList() == generatedActivities
            ) {
                "Care activities have changed. Please generate the plan again."
            }

            val existing =
                carePlanOrchestrator.getCarePlanByDate(date)

            if (existing != null) {
                if (!checkAction(
                        "Replace Care Plan",
                        "A care plan already exists for $date",
                        "Replace the existing schedule?"
                    )
                ) return
            }

            carePlanOrchestrator.saveCarePlan(date, result)

            savedPlanDatePicker.value = date

            showInfo(
                "Care Plan Saved",
                "Care plan saved successfully"
            )

        } catch (e: IllegalArgumentException) {
            showError(
                "Save Care Plan",
                e.message ?: "Unable to save care plan"
            )
        }
    }


    @FXML
    private fun handleLoadCarePlan() {
        try {
            val date = savedPlanDatePicker.value
                ?: throw IllegalArgumentException(
                    "Please select a plan date"
                )

            val plan = carePlanOrchestrator.getCarePlanByDate(date)
                ?: throw IllegalArgumentException(
                    "No saved care plan found for $date"
                )

            scheduleItems.setAll(plan.activities)

            generationStatusLabel.text =
                "Saved care plan: ${plan.activities.size} activities - $date"

            showInfo(
                "Care Plan Loaded",
                "Saved care plan loaded successfully"
            )

        } catch (e: IllegalArgumentException) {
            showError(
                "Load Care Plan",
                e.message ?: "Unable to load care plan"
            )
        }
    }


    @FXML
    private fun handleDeleteCarePlan() {
        try {
            val date = savedPlanDatePicker.value
                ?: throw IllegalArgumentException(
                    "Please select a plan date"
                )

            val plan = carePlanOrchestrator.getCarePlanByDate(date)
                ?: throw IllegalArgumentException(
                    "No saved care plan found for $date"
                )

            if (!checkAction(
                    "Delete Care Plan",
                    "Delete care plan for $date?",
                    "This action will remove the saved schedule."
                )
            ) return

            carePlanOrchestrator.deleteCarePlan(plan.planId)

            scheduleItems.clear()
            generationStatusLabel.text = "No care plan displayed"

            generatedResult = null
            generatedDate = null
            generatedActivities = emptyList()

            showInfo(
                "Care Plan Deleted",
                "Saved care plan deleted successfully"
            )

        } catch (e: IllegalArgumentException) {
            showError(
                "Delete Care Plan",
                e.message ?: "Unable to delete care plan"
            )
        }
    }


}
