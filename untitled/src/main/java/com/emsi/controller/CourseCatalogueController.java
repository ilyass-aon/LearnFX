package com.emsi.controller;

import com.emsi.model.entity.Cours;
import com.emsi.service.CourseService; // Nous allons le créer à l'étape suivante
import com.emsi.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import java.util.List;

public class CourseCatalogueController {

    // Élément de la Vue (FXML)
    @FXML
    private TableView<Cours> courseTable;
    @FXML
    private TableColumn<Cours, String> titleColumn;
    @FXML
    private TableColumn<Cours, String> levelColumn;
    @FXML
    private TableColumn<Cours, String> teacherColumn;
    @FXML
    private Label statusLabel;

    // Dépendance à la couche Service
    private final CourseService courseService = new CourseService();
    private final ObservableList<Cours> courseList = FXCollections.observableArrayList();

    /**
     * Méthode appelée après le chargement du FXML.
     */
    public void initialize() {
        // 1. Initialisation des colonnes pour mapper les propriétés de l'entité Cours
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("titre"));
        levelColumn.setCellValueFactory(new PropertyValueFactory<>("niveau"));

        // La colonne Enseignant nécessite un traitement spécial (récupérer le nom)
        teacherColumn.setCellValueFactory(cellData -> {
            Cours cours = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(cours.getEnseignant().getNom());
        });

        // 2. Lier la liste observable à la table
        courseTable.setItems(courseList);

        // 3. Charger les données initiales
        loadCourses();
    }

    private void loadCourses() {
        try {
            List<Cours> courses = courseService.findAllCourses();
            courseList.setAll(courses);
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
        // Logique de filtrage ici (appellera une méthode filtrée dans CourseService)
        System.out.println("Filtrage déclenché.");
        // Pour l'instant, on se contente de recharger.
        loadCourses();
    }

    @FXML
    private void handleCreateCourse(ActionEvent event) {
        // Logique pour ouvrir une nouvelle fenêtre de création de cours
        System.out.println("Ouverture de la fenêtre de création de cours.");
        // TODO: Implémenter le changement de scène
    }
}