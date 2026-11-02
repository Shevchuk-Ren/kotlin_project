
import javafx.application.Application
import javafx.geometry.Insets
import javafx.geometry.Pos
import javafx.scene.Scene
import javafx.stage.Stage
import javafx.fxml.FXMLLoader
import javafx.scene.Parent


class DesktopMain : Application() {

    override fun start(stage: Stage) {
        val url = javaClass.getResource("/fxml/MainView.fxml")
        ?: error("MainView.fxml not found")
        
        val root: Parent = FXMLLoader.load(url)
        val scene = Scene(root, 1000.0, 650.0)
        

        stage.title = "Wildlife Rescue Manager"
        stage.scene = scene
        stage.show()
    }
}

fun main() {
    Application.launch(DesktopMain::class.java)
}
