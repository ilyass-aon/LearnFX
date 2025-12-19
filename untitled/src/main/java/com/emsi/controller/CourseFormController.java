package com.emsi.controller;

import com.emsi.dao.impl.GenericDaoImpl;
import com.emsi.model.entity.Cours;
import com.emsi.model.entity.Enseignant;
import com.emsi.service.CourseService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.List;

public class CourseFormController {

    @FXML private TextField titleField;
    @FXML private TextField levelField;
    @FXML private ComboBox<Enseignant> teacherComboBox;
    @FXML private Label errorLabel;

    private Stage dialogStage;
    private boolean saveClicked = false;
    private final CourseService courseService = new CourseService();
    private final GenericDaoImpl<Enseignant> enseignantDao = new GenericDaoImpl<>(Enseignant.class);

    @FXML
    public void initialize() {
        // 1. Charger les enseignants
        List<Enseignant> teachers = enseignantDao.findAll();
        teacherComboBox.setItems(FXCollections.observableArrayList(teachers));

        // 2. Personnaliser l'affichage dans la ComboBox (pour ne pas voir l'adresse mémoire)
        teacherComboBox.setConverter(new StringConverter<Enseignant>() {
            @Override
            public String toString(Enseignant teacher) {
                return (teacher == null) ? "" : teacher.getNom();
            }
            @Override
            public Enseignant fromString(String string) { return null; }
        });
    }

    public void setDialogStage(Stage dialogStage) { this.dialogStage = dialogStage; }
    public boolean isSaveClicked() { return saveClicked; }

    @FXML
    private void handleSave() {
        if (isInputValid()) {
            Cours newCourse = new Cours(null, titleField.getText(), levelField.getText(), teacherComboBox.getValue());
            courseService.saveCourse(newCourse);
            saveClicked = true;
            dialogStage.close();
        }
    }

    private boolean isInputValid() {
        if (titleField.getText().isEmpty() || levelField.getText().isEmpty() || teacherComboBox.getValue() == null) {
            errorLabel.setText("Veuillez remplir tous les champs et choisir un enseignant.");
            return false;
        }
        return true;
    }

    @FXML private void handleCancel() { dialogStage.close(); }
}