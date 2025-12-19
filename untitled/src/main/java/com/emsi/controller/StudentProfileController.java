package com.emsi.controller;

import com.emsi.model.entity.Etudiant;
import com.emsi.model.entity.Inscription;
import com.emsi.service.EtudiantService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class StudentProfileController {

    @FXML private Label studentNameLabel;
    @FXML private TableView<Inscription> resultsTable;
    @FXML private TableColumn<Inscription, String> courseColumn;
    @FXML private TableColumn<Inscription, Double> noteColumn;
    @FXML private TableColumn<Inscription, Double> progressColumn;

    private final EtudiantService etudiantService = new EtudiantService();
    private Stage dialogStage;

    @FXML
    public void initialize() {
        courseColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCours().getTitre()));

        noteColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getNote().getValeur()).asObject());

        progressColumn.setCellValueFactory(new PropertyValueFactory<>("progression"));
    }

    public void setEtudiant(Long etudiantId) {
        Etudiant etudiant = etudiantService.getEtudiantWithInscriptions(etudiantId);
        if (etudiant != null) {
            studentNameLabel.setText(etudiant.getNom() + " (" + etudiant.getEmail() + ")");
            resultsTable.setItems(FXCollections.observableArrayList(etudiant.getInscriptions()));
        }
    }

    public void setDialogStage(Stage stage) { this.dialogStage = stage; }

    @FXML private void handleClose() { dialogStage.close(); }
}