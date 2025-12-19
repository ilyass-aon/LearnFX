package com.emsi.controller;

import com.emsi.dao.impl.GenericDaoImpl;
import com.emsi.model.entity.Etudiant;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class StudentFormController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private Label errorLabel;

    private Stage dialogStage;
    private final GenericDaoImpl<Etudiant> etudiantDao = new GenericDaoImpl<>(Etudiant.class);
    private boolean saveClicked = false;

    public void setDialogStage(Stage dialogStage) { this.dialogStage = dialogStage; }
    public boolean isSaveClicked() { return saveClicked; }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
            try {
                Etudiant newEtudiant = new Etudiant(null, nameField.getText(), emailField.getText());
                etudiantDao.save(newEtudiant);
                saveClicked = true;
                dialogStage.close();
            } catch (Exception e) {
                // Capturera les violations de contrainte UNIQUE sur l'email
                errorLabel.setText("Erreur : Cet email est déjà utilisé ou invalide.");
                e.printStackTrace();
            }
        }
    }

    private boolean isInputValid() {
        if (nameField.getText().isEmpty() || emailField.getText().isEmpty()) {
            errorLabel.setText("Veuillez remplir tous les champs.");
            return false;
        }
        if (!emailField.getText().contains("@")) {
            errorLabel.setText("Format d'email invalide.");
            return false;
        }
        return true;
    }

    @FXML private void handleCancel() { dialogStage.close(); }
}