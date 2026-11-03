package controller

import domain.enums.CaseStatus
import domain.enums.Animals
import domain.enums.CaseCare
import domain.CaseRescue
import repository.RescueCaseRepository
import service.RescueCaseService

import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.collections.FXCollections
import javafx.beans.property.ReadOnlyObjectWrapper
import javafx.beans.property.ReadOnlyStringWrapper

class FacilitiesController {
    @FXML
    private fun handleDel() {
        println("delete")
    }
    @FXML
    private fun handleClear() {
        println("clear")
    }
    @FXML
    private fun handleSave() {
        println("save")
    }
}