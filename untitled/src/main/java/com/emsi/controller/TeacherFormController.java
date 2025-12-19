package com.emsi.controller;

import com.emsi.dao.impl.GenericDaoImpl;
import com.emsi.model.entity.Enseignant;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class TeacherFormController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private Label errorLabel;

    private Stage dialogStage;
    private boolean saveClicked = false;
    private final GenericDaoImpl<Enseignant> teacherDao = new GenericDaoImpl<>(Enseignant.class);

    public void setDialogStage(Stage dialogStage) { this.dialogStage = dialogStage; }
    public boolean isSaveClicked() { return saveClicked; }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
            try {
                Enseignant newTeacher = new Enseignant(null, nameField.getText(), emailField.getText());
                teacherDao.save(newTeacher);
                saveClicked = true;
                dialogStage.close();
            } catch (Exception e) {
                errorLabel.setText("Erreur : Cet email est déjà utilisé.");
            }
        }
    }

    private boolean isInputValid() {
        if (nameField.getText().isEmpty() || emailField.getText().isEmpty()) {
            errorLabel.setText("Champs obligatoires.");
            return false;
        }
        return true;
    }

    @FXML private void handleCancel() { dialogStage.close(); }
}