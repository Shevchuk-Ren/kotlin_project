import controller.*
import javafx.application.Application
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import javafx.scene.Scene
import javafx.stage.Stage
import orchestrator.AnimalCaseOrchestrator
import orchestrator.CarePlanOrchestrator
import persistence.DataPersistenceService
import persistence.PersistenceManager
import repository.*
import service.*


class DesktopMain : Application() {
    private var dataPersistenceService: DataPersistenceService? = null
    private var dataLoadedSuccessfully = false


    override fun start(stage: Stage) {

//        repositories
        val rescueRepository = RescueCaseRepository()
        val rescueService = RescueCaseService(rescueRepository)

        val facilityRepository = FacilityRepository()
        val facilityService = FacilityService(facilityRepository)

        val equipmentRepository = EquipmentRepository()
        val equipmentService = EquipmentService(equipmentRepository)

        val staffRepository = StaffRepository()
        val staffService = StaffService(staffRepository)

        val animalRepository = AnimalRepository()
        val animalService = AnimalService(animalRepository)

        val resourcesRepository = CareResourcesRepository()
        val resourcesService = CareResourcesService(resourcesRepository)

        val matchingService = ResourceMatchingService(
            facilityService,
            equipmentService,
            staffService,
            resourcesService
        )

        val staffAvailabilityRepository = StaffAvailabilityRepository()

        val staffAvailabilityService = StaffAvailabilityService(
            staffAvailabilityRepository,
            staffService
        )

        val carePlanRepository = CarePlanRepository()

        val carePlanService = CarePlanService(
            animalService,
            resourcesService,
            staffService,
            staffAvailabilityService,
            facilityService,
            equipmentService,
            carePlanRepository
        )


//        persistence
        val persistenceManager = PersistenceManager()
        val persistenceService = DataPersistenceService(
            persistenceManager = persistenceManager,
            rescueRepository,
            facilityRepository,
            equipmentRepository,
            staffRepository,
            animalRepository,
            resourcesRepository,
            staffAvailabilityRepository,
            carePlanRepository = carePlanRepository

        )
//        restored saved data before loading fxml
        persistenceService.loadData()
        dataPersistenceService = persistenceService


        val animalCaseOrchestrator = AnimalCaseOrchestrator(
            animalService = animalService,
            resourcesService = resourcesService,
            facilityService = facilityService,
            caseService = rescueService,
            matchingService = matchingService
        )


        val carePlanOrchestrator = CarePlanOrchestrator(
            carePlanService,
            matchingService
        )

        val loader = FXMLLoader(
            javaClass.getResource("/fxml/MainView.fxml") ?: error("MainView.fxml not found")
        )

        loader.setControllerFactory { controllerClass ->
            when (controllerClass) {
                CasesController::class.java ->
                    CasesController(rescueService)

                EquipmentController::class.java ->
                    EquipmentController(equipmentService)

                FacilitiesController::class.java ->
                    FacilitiesController(facilityService)

                StaffController::class.java ->
                    StaffController(staffService)

                AnimalCaseController::class.java ->
                    AnimalCaseController(animalCaseOrchestrator)

                CarePlanController::class.java ->
                    CarePlanController(
                        staffAvailabilityService,
                        staffService,
                        animalCaseOrchestrator,
                        carePlanOrchestrator
                    )

                else ->
                    controllerClass.getDeclaredConstructor().newInstance()
            }

        }


        val root = loader.load<Parent>()
        val scene = Scene(root, 1000.0, 650.0)


        stage.title = "Wildlife Rescue Manager"
        stage.scene = scene
        stage.show()

        dataLoadedSuccessfully = true
    }

    override fun stop() {
        try {
            if (dataLoadedSuccessfully) {
                dataPersistenceService?.saveData()
            }
        } finally {
            super.stop()
        }


    }
}

fun main() {
    Application.launch(DesktopMain::class.java)
}
