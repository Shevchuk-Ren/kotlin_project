package controller

import domain.enums.*
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.scene.control.*
import javafx.scene.layout.GridPane
import javafx.stage.Modality
import javafx.stage.Stage
import model.AnimalCareRow
import model.FacilityOption
import orchestrator.AnimalCaseOrchestrator

class AnimalCaseController(
    private val orchestrator: AnimalCaseOrchestrator
) {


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
    private lateinit var conditionColumn: TableColumn<AnimalCareRow, String>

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
    private lateinit var assignedFacComboBox: ComboBox<FacilityOption>

    // label
    @FXML
    private lateinit var assignedFacLabel: Label

    @FXML
    fun initialize() {
        assignedFacLabel.text = "Select facility to check availability"

        loadRescueCases()


        speciesComboBox.items.setAll(
            Animals.entries
        )
        conditionComboBox.items.setAll(
            AnimalStatus.entries
        )
        typeComboBox.items.setAll(
            FacilityType.entries
        )
        statusComboBox.items.setAll(
            CaseStatus.entries
        )
        sexComboBox.items.setAll(
            AnimalSex.entries
        )
        statusComboBox.value = CaseStatus.entries.first()


        setupTable()
        loadAllItems()

//        listener
        animalsCareTable.selectionModel.selectedItemProperty().addListener { _, _, selectedValue ->

            if (selectedValue != null) {
                loadToForm(selectedValue)
            }
        }
        typeComboBox.valueProperty().addListener { _, _, _ ->
            assignedFacComboBox.items.clear()
            assignedFacComboBox.value = null
            assignedFacLabel.text = "Open Assigned Facility to find suitable faciliries"
        }
        speciesComboBox.valueProperty().addListener { _, _, _ ->
            assignedFacComboBox.items.clear()
            assignedFacComboBox.value = null
            assignedFacLabel.text = "Open Assigned Facility to find suitable faciliries"
        }
        featureGrid.children.filterIsInstance<CheckBox>().forEach { checkbox ->
            checkbox.selectedProperty().addListener { _, _, _ ->
                assignedFacComboBox.items.clear()
                assignedFacComboBox.value = null
                assignedFacLabel.text = "Open Assigned Facility to find suitable faciliries"
            }
        }
        caseCombobox.setOnShowing {
            loadRescueCases()
        }
        assignedFacComboBox.setOnShowing {
            loadAssignedFacilities()
        }
    }

    private fun loadAllItems() {
        animalCareItems.setAll(orchestrator.getAllAnimalCaseItems())
    }

    private fun formatReference(id: Int): String {
        return "AC-${id.toString().padStart(3, '0')}"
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
        animalIdColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(formatReference(cell.value.animal.animalId))
        }

        rescueIdColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.animal.caseId.toString())
        }

        speciesColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.animal.species.toString())
        }

        statusColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.resources.status.toString())
        }
        conditionColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(cell.value.animal.condition.toString())
        }
        facilityColumn.setCellValueFactory { cell ->
            ReadOnlyStringWrapper(orchestrator.getFacilityNameById(cell.value.resources.assignedFacility))
        }
        animalsCareTable.items = animalCareItems
    }

    private fun loadRescueCases() {
        val selectId = caseCombobox.value


        val casesId = orchestrator.getCasesId()

        caseCombobox.items.setAll(
            casesId
        )
        caseCombobox.value = selectId?.takeIf { it in casesId }
    }

    private fun loadFacilities() {
        val selectFacility = assignedFacComboBox.value


        val facilitiesList = orchestrator.getAllFacilities().map { facility ->
            FacilityOption(
                id = facility.facilityId,
                label = "${facility.name} - ${facility.location}"
            )
        }

        assignedFacComboBox.items.setAll(
            facilitiesList
        )
        assignedFacComboBox.value = selectFacility?.takeIf { it in facilitiesList }
    }

    private fun loadAssignedFacilities() {
        val selectFacility = assignedFacComboBox.value?.id
        val facilityType = typeComboBox.value
        val species = speciesComboBox.value
        val requiredFeatures = getSelectedCheckboxes<FacilityFeature>(featureGrid)


        val facilitiesList = orchestrator.getSuitableFacilities(
            species,
            requiredFeatures,
            facilityType,
            animalId = animalsCareTable.selectionModel.selectedItem?.animal?.animalId
        ).map { facility ->
            FacilityOption(
                id = facility.facilityId,
                label = "${facility.name} - ${facility.location}"
            )
        }
        if (species == null) {
            assignedFacComboBox.items.clear()
            assignedFacComboBox.value = null
            return
        }


        assignedFacComboBox.items.setAll(
            facilitiesList
        )
        // assignedFacComboBox.value = selectFacility?.takeIf{it in facilitiesList}
        assignedFacComboBox.value = facilitiesList.find { it.id == selectFacility }

        assignedFacLabel.text =
            if (facilitiesList.isEmpty()) {
                "No suitable facilities found"
            } else {
                "${facilitiesList.size} suitable found"
            }


    }

    private fun loadToForm(animalCase: AnimalCareRow) {

        animalIdField.text = formatReference(animalCase.animal.animalId)
        caseCombobox.value = animalCase.animal.caseId
        speciesComboBox.value = animalCase.animal.species
        sexComboBox.value = animalCase.animal.sex
        conditionComboBox.value = animalCase.animal.condition
        loadCheckBox(requirementsGrid, animalCase.resources.requirements ?: emptySet())
        rehCaseTextArea.text = animalCase.resources.rehabilitationCase
        loadCheckBox(staffSkillsGrid, animalCase.resources.staffSkills ?: emptySet())
        loadCheckBox(equipmentGrid, animalCase.resources.equipment ?: emptySet())
        loadCheckBox(featureGrid, animalCase.resources.features ?: emptySet())
        typeComboBox.value = animalCase.resources.facilityType
        statusComboBox.value = animalCase.resources.status

        loadAssignedFacilities()
        assignedFacComboBox.value = assignedFacComboBox.items.find {
            it.id == animalCase.resources.assignedFacility
        }
    }


    private fun clearCheckBox(grid: GridPane) {
        grid.children.filterIsInstance<CheckBox>().forEach { it.isSelected = false }
    }

    private inline fun <reified T : Enum<T>> getSelectedCheckboxes(
        grid: GridPane
    ): Set<T> {
        val item = grid.children
            .filterIsInstance<CheckBox>()
            .filter { it.isSelected }
            .map { checkbox ->
                val value = checkbox.userData as? String
                    ?: throw IllegalArgumentException("Missing userData for checkbox: ${checkbox.text}")
                enumValueOf<T>(value)
            }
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
    private fun handleFindMatching() {
        try {
            println("Open")
            val species = speciesComboBox.value
                ?: throw IllegalArgumentException("Please select an animal species first")

            val requiredFeatures =
                getSelectedCheckboxes<FacilityFeature>(featureGrid)

            val requiredEquipment =
                getSelectedCheckboxes<EquipmentType>(equipmentGrid)

            val requiredSkills =
                getSelectedCheckboxes<StaffSkills>(staffSkillsGrid)

            val facilityType = typeComboBox.value

            val preferredFacilityId = assignedFacComboBox.value?.id

            val currentAnimalId =
                animalsCareTable.selectionModel.selectedItem?.animal?.animalId

            val loader = FXMLLoader(
                javaClass.getResource("/fxml/ResourceMatchingView.fxml")
                    ?: error("ResourceMatchingView.fxml not found")
            )
            loader.setControllerFactory { controllerClass ->
                when (controllerClass) {
                    ResourceMatchingController::class.java ->
                        ResourceMatchingController(orchestrator)

                    else ->
                        controllerClass.getDeclaredConstructor().newInstance()
                }
            }


            val root = loader.load<Parent>()

            val controller = loader.getController<ResourceMatchingController>()

            controller.setMatchingRequirements(
                species = species,
                facilityType = facilityType,
                features = requiredFeatures,
                equipment = requiredEquipment,
                skills = requiredSkills,
                preferredFacilityId = preferredFacilityId,
                currentAnimalId = currentAnimalId
            )

            Stage().apply {
                title = "Resource Matching"
                scene = Scene(root, 950.0, 550.0)
                initModality(Modality.WINDOW_MODAL)
                initOwner(animalsCareTable.scene.window)
            }.showAndWait()

        } catch (e: Exception) {
            e.printStackTrace()

            var cause: Throwable? = e
            while (cause?.cause != null) {
                cause = cause.cause
            }

            showError(
                "Resource Matching",
                "${cause?.javaClass?.simpleName}: ${cause?.message}"
            )
        }
    }


    @FXML
    private fun handleSave() {
        println("save")
        try {
            val selectAnimalCase = animalsCareTable.selectionModel.selectedItem

            val sex = sexComboBox.value ?: throw IllegalArgumentException("Please select a sex")

            val species = speciesComboBox.value ?: throw IllegalArgumentException("Please select species")

            val caseId = caseCombobox.value ?: throw IllegalArgumentException("Please select a case")

            val condition = conditionComboBox.value ?: throw IllegalArgumentException("Please select conditon")

            val requiredFeatures = getSelectedCheckboxes<FacilityFeature>(featureGrid)
            val facilityType = typeComboBox.value
            val assignedFacility = assignedFacComboBox.value?.id
            val animalId = selectAnimalCase?.animal?.animalId


            if (selectAnimalCase == null) {

                if (assignedFacility != null) {
                    val suitable = orchestrator.checkAssignedFacility(
                        assignedFacility,
                        species,
                        requiredFeatures = requiredFeatures,
                        facilityType = facilityType,


                        )
                    if (!suitable) {
                        loadAssignedFacilities()
                        throw IllegalArgumentException("Update assigned facility")
                    }
                }

                val newAnimalCase = orchestrator.createAnimalCase(
                    caseId = caseId,
                    species = species,
                    sex = sex,
                    condition = condition,
                    requirements = getSelectedCheckboxes<CaseCare>(requirementsGrid),
                    rehabilitationCase = rehCaseTextArea.text,
                    staffSkills = getSelectedCheckboxes<StaffSkills>(staffSkillsGrid),
                    equipment = getSelectedCheckboxes<EquipmentType>(equipmentGrid),
                    features = requiredFeatures,
                    facilityType = facilityType,
                    status = statusComboBox.value,
                    assignedFacility = assignedFacComboBox.value?.id

                )
                animalCareItems.add(newAnimalCase)

                animalIdField.text = formatReference(newAnimalCase.animal.animalId)
                animalsCareTable.selectionModel.select(newAnimalCase)

                showInfo("Saved", "Animal case created successfully")
            } else {
                val confirmed = checkAction(
                    "Update Animal Case",
                    "Update ${formatReference(selectAnimalCase.animal.animalId)}?",
                    "Are you sure you want to update?"
                )

                if (!confirmed) return
                if (assignedFacility != null) {
                    val suitable = orchestrator.checkAssignedFacility(
                        assignedFacility,
                        species,
                        requiredFeatures = requiredFeatures,
                        facilityType = facilityType,
                        animalId = animalId


                    )
                    if (!suitable) {
                        loadAssignedFacilities()
                        throw IllegalArgumentException("Update assigned facility first")
                    }
                }
                val updateAnimal = orchestrator.updateAnimalCase(
                    animalId = selectAnimalCase.animal.animalId,
                    caseId = caseId,
                    species = species,
                    sex = sex,
                    condition = condition,
                    requirements = getSelectedCheckboxes<CaseCare>(requirementsGrid),
                    rehabilitationCase = rehCaseTextArea.text,
                    staffSkills = getSelectedCheckboxes<StaffSkills>(staffSkillsGrid),
                    equipment = getSelectedCheckboxes<EquipmentType>(equipmentGrid),
                    features = getSelectedCheckboxes<FacilityFeature>(featureGrid),
                    facilityType = typeComboBox.value,
                    status = statusComboBox.value,
                    assignedFacility = assignedFacComboBox.value?.id
                )

                animalsCareTable.refresh()

                animalIdField.text = formatReference(updateAnimal.animal.animalId)

                showInfo("Updated", "Facility updated successfully")
            }


        } catch (e: IllegalArgumentException) {
            showError("Error!", e.message ?: "Invalid Data")
        }


    }

    @FXML
    private fun handleDel() {
        println("del")

        try {
            val selectAnimalCase = animalsCareTable.selectionModel.selectedItem

            if (selectAnimalCase == null) {
                showError("No case selected", "Please select animal case first")
                return
            }

            val confirmed = checkAction(
                "Delete Animal Case",
                "Delete ${formatReference(selectAnimalCase.animal.animalId)}?",
                "Are you sure you want to delete?"
            )

            if (!confirmed) return

            orchestrator.deleteAnimalCaseById(selectAnimalCase.animal.animalId)

            animalCareItems.remove(selectAnimalCase)
            handleClear()

            showInfo("Deleted", "Animal Case deleted successfully")

        } catch (e: IllegalArgumentException) {
            showError("Delete failed", e.message ?: "Animal Case could not be found")
        }
    }

    @FXML
    private fun handleClear() {
        println("clear")

        animalsCareTable.selectionModel.clearSelection()
        animalIdField.clear()
        caseCombobox.value = null
        speciesComboBox.value = null
        sexComboBox.value = null
        conditionComboBox.value = null
        clearCheckBox(requirementsGrid)
        rehCaseTextArea.clear()
        clearCheckBox(staffSkillsGrid)
        clearCheckBox(equipmentGrid)
        clearCheckBox(featureGrid)
        typeComboBox.value = null
        statusComboBox.value = CaseStatus.entries.first()
        assignedFacComboBox.value = null
    }
}