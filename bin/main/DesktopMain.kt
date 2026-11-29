
import controller.AnimalCaseController
import controller.CasesController
import controller.EquipmentController
import controller.FacilitiesController
import controller.StaffController
import javafx.application.Application
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.stage.Stage
import javafx.fxml.FXMLLoader
import javafx.scene.Parent
import orchestrator.AnimalCaseOrchestrator
import repository.AnimalRepository
import repository.CareResourcesRepository
import repository.EquipmentRepository
import repository.FacilityRepository
import repository.RescueCaseRepository
import repository.StaffRepository
import service.AnimalService
import service.CareResourcesService
import service.EquipmentService
import service.FacilityService
import service.RescueCaseService
import service.StaffService


class DesktopMain : Application() {


    override fun start(stage: Stage) {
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
        
        val resorcesRepository = CareResourcesRepository()
        
        val resourcesService = CareResourcesService(resorcesRepository)
        
        val animalCaseOrchestrator = AnimalCaseOrchestrator(animalService = animalService, resourcesService = resourcesService, facilityService = facilityService, caseService = rescueService)
        
        val loader = FXMLLoader(
            javaClass.getResource("/fxml/MainView.fxml")?: error("MainView.fxml not found")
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
                
                else ->
                    controllerClass.getDeclaredConstructor().newInstance()
            }
        }
    
        // val url = javaClass.getResource("/fxml/MainView.fxml")
        // ?: error("MainView.fxml not found")
        
        val root = loader.load<Parent>()
        val scene = Scene(root, 1000.0, 650.0)
        

        stage.title = "Wildlife Rescue Manager"
        stage.scene = scene
        stage.show()
    }
}

fun main() {
    Application.launch(DesktopMain::class.java)
}
