package com.emsi.controller;

import com.emsi.App;
import com.emsi.model.entity.Cours;
import com.emsi.service.CourseService; // Nous allons le créer à l'étape suivante
import com.emsi.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;


import java.util.List;

public class CourseCatalogueController {

    // Élément de la Vue (FXML)
    @FXML private TableView<Cours> courseTable;
    @FXML private TableColumn<Cours, String> titleColumn;
    @FXML private TableColumn<Cours, String> levelColumn;
    @FXML private TableColumn<Cours, String> teacherColumn;
    @FXML private Label statusLabel;
    @FXML private TextField filterByTeacher;
    @FXML private TextField filterByLevel;
    @FXML private TableColumn<Cours, Void> actionColumn;

    // Dépendance à la couche Service
    private final CourseService courseService = new CourseService();

    //  listes pour la gestion des données
    private final ObservableList<Cours> masterData = FXCollections.observableArrayList();
    private FilteredList<Cours> filteredData;

    /**
     * Méthode appelée après le chargement du FXML.
     */
    public void initialize() {
        // Configuration des colonnes
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("titre"));
        levelColumn.setCellValueFactory(new PropertyValueFactory<>("niveau"));
        teacherColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEnseignant().getNom()));

        // Initialisation de la FilteredList à partir de masterData
        filteredData = new FilteredList<>(masterData, p -> true);

        // Lier la FilteredList à la TableView (Une seule fois !)
        courseTable.setItems(filteredData);

        //Charger les données depuis la base
        loadCourses();

        // Filtrage automatique pendant la saisie
        filterByTeacher.textProperty().addListener((obs, old, newValue) -> handleFilterAction());
        filterByLevel.textProperty().addListener((obs, old, newValue) -> handleFilterAction());

        configureActionColumn();
    }

    private void configureActionColumn() {
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");

            {
                deleteBtn.setStyle("-fx-background-color: #ff4d4d; -fx-text-fill: white; -fx-cursor: hand;");
                deleteBtn.setOnAction(event -> {
                    Cours cours = getTableView().getItems().get(getIndex());
                    handleDeleteCourse(cours);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteBtn);
                }
            }
        });
    }

    private void handleDeleteCourse(Cours cours) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Suppression du cours : " + cours.getTitre());
        alert.setContentText("Voulez-vous vraiment supprimer ce cours ?");

        if (alert.showAndWait().get() == ButtonType.OK) {
            courseService.deleteCourse(cours.getId());
            refreshTable(); // Recharge la table pour faire disparaître la ligne
        }
    }



    @FXML
    private void handleFilterAction() {
        String teacherFilter = filterByTeacher.getText().toLowerCase();
        String levelFilter = filterByLevel.getText().toLowerCase();

        // Appliquer le prédicat de filtrage
        filteredData.setPredicate(cours -> {
            // Si les filtres sont vides, on affiche tout
            boolean teacherMatch = teacherFilter == null || teacherFilter.isEmpty() ||
                    cours.getEnseignant().getNom().toLowerCase().contains(teacherFilter);

            boolean levelMatch = levelFilter == null || levelFilter.isEmpty() ||
                    cours.getNiveau().toLowerCase().contains(levelFilter);

            return teacherMatch && levelMatch;
        });
    }

    private void loadCourses() {
        try {
            List<Cours> courses = courseService.findAllCourses();
            masterData.setAll(courses); // On remplit masterData, filteredData suit automatiquement
            statusLabel.setText("Total des cours : " + courses.size());
        } catch (Exception e) {
            statusLabel.setText("Erreur de chargement des cours: " + e.getMessage());
            e.printStackTrace();
        }
        courseTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && courseTable.getSelectionModel().getSelectedItem() != null) {
                Cours selectedCourse = courseTable.getSelectionModel().getSelectedItem();
                viewCourseDetails(selectedCourse);
            }
        });
    }

    private void viewCourseDetails(Cours cours) {
        //  Charger la scène de détail
        CourseDetailController controller = SceneManager.loadScene(
                "CourseDetailView.fxml",
                "Détail du Cours : " + cours.getTitre()
        );
        if (controller != null) {
            controller.setCourse(cours);
        }
    }

    @FXML
    private void handleFilterAction(ActionEvent event) {
        String teacherFilter = filterByTeacher.getText() == null ? "" : filterByTeacher.getText().toLowerCase();
        String levelFilter = filterByLevel.getText() == null ? "" : filterByLevel.getText().toLowerCase();

        filteredData.setPredicate(cours -> {
            boolean teacherMatch = cours.getEnseignant().getNom().toLowerCase().contains(teacherFilter);
            boolean levelMatch = cours.getNiveau().toLowerCase().contains(levelFilter);
            return teacherMatch && levelMatch;
        });
    }

    @FXML
    private void handleCreateCourse(ActionEvent event) {
        // Logique pour ouvrir une nouvelle fenêtre de création de cours
        System.out.println("Ouverture de la fenêtre de création de cours.");
        // TODO: Implémenter le changement de scène
    }
    @FXML
    private void handleNewStudent() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/emsi/view/StudentFormView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Nouvel Étudiant");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));

            StudentFormController controller = loader.getController();
            controller.setDialogStage(stage);

            stage.showAndWait();

            if (controller.isSaveClicked()) {
                System.out.println("Nouvel étudiant ajouté avec succès !");
                // Optionnel : Rafraîchir une liste si vous en avez une ici
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleNewCourse() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/emsi/view/CourseFormView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Nouveau Cours");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));

            CourseFormController controller = loader.getController();
            controller.setDialogStage(stage);

            stage.showAndWait();

            if (controller.isSaveClicked()) {
                refreshTable(); // Recharger la liste des cours pour voir le nouveau
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleNewTeacher() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/emsi/view/TeacherFormView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Nouvel Enseignant");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));

            TeacherFormController controller = loader.getController();
            controller.setDialogStage(stage);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void refreshTable() {
        loadCourses();
    }
}