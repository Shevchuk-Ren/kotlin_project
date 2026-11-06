package controller

import javafx.beans.property.ReadOnlyObjectWrapper
import javafx.beans.property.ReadOnlyStringWrapper
import javafx.collections.FXCollections
import javafx.fxml.FXML
import javafx.scene.control.*
import repository.RescueCaseRepository
import service.RescueCaseService
import java.time.LocalDate

class AnimalCaseController {
    @FXML
    private fun handleSave() {
        println("save")
    }
    @FXML
    private fun handleDel() {
        println("del")
    }
    @FXML
    private fun handleClear() {
        println("clear")
    }
}