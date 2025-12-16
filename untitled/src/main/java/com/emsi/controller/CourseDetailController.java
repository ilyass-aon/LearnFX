package com.emsi.controller;

import com.emsi.model.entity.Cours;
import com.emsi.model.entity.Inscription;
import com.emsi.model.entity.Chapitre;
import com.emsi.service.CourseService;
import com.emsi.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;
import java.util.stream.Collectors;
import javafx.scene.control.TableCell;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import com.emsi.App;
import java.io.IOException;

public class CourseDetailController {

    @FXML private Label courseTitleLabel;
    @FXML private TableView<Chapitre> chapterTable;
    @FXML private TableColumn<Chapitre, Integer> orderColumn;
    @FXML private TableColumn<Chapitre, String> chapterTitleColumn;

    @FXML private TableView<Inscription> inscriptionTable;
    @FXML private TableColumn<Inscription, String> studentNameColumn;
    @FXML private TableColumn<Inscription, Double> progressionColumn;
    @FXML private TableColumn<Inscription, Double> noteValueColumn;
    @FXML private TableColumn<Inscription, Void> actionNoteColumn;

    private Cours selectedCourse;
    private final CourseService courseService = new CourseService();

    public void setCourse(Cours course) {
        this.selectedCourse = courseService.findCourseDetailsById(course.getId()); // Chargement des détails (chapitres, inscrits)

        if (this.selectedCourse != null) {
            courseTitleLabel.setText("Détail du Cours : " + this.selectedCourse.getTitre());
            loadChapterData();
            loadInscriptionData();
            initializeActionColumn();
        } else {
            courseTitleLabel.setText("Cours non trouvé.");
        }
    }

    @FXML
    public void initialize() {
        // Initialisation des colonnes de Chapitre
        orderColumn.setCellValueFactory(new PropertyValueFactory<>("ordre"));
        chapterTitleColumn.setCellValueFactory(new PropertyValueFactory<>("titre"));

        // Initialisation des colonnes d'Inscription
        studentNameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEtudiant().getNom()));

        progressionColumn.setCellValueFactory(new PropertyValueFactory<>("progression"));

        // Note finale (Utilise la relation One-to-One vers Note)
        noteValueColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getNote().getValeur()).asObject());
    }

    private void loadChapterData() {
        if (selectedCourse.getChapitres() != null) {
            ObservableList<Chapitre> chapters = FXCollections.observableArrayList(selectedCourse.getChapitres().stream()
                    .sorted((c1, c2) -> c1.getOrdre().compareTo(c2.getOrdre()))
                    .collect(Collectors.toList()));
            chapterTable.setItems(chapters);
        }
    }

    private void loadInscriptionData() {
        if (selectedCourse.getInscriptions() != null) {
            ObservableList<Inscription> inscriptions = FXCollections.observableArrayList(selectedCourse.getInscriptions());
            inscriptionTable.setItems(inscriptions);
        }
    }

    private void initializeActionColumn() {
        // Implémentation du bouton de saisie de note dans la colonne Action
        Callback<TableColumn<Inscription, Void>, TableCell<Inscription, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Inscription, Void> call(final TableColumn<Inscription, Void> param) {
                final TableCell<Inscription, Void> cell = new TableCell<>() {
                    private final Button btn = new Button("Saisir");

                    {
                        btn.setOnAction(event -> {
                            Inscription data = getTableView().getItems().get(getIndex());
                            openNoteInputScreen(data); // Appel de la fonction pour ouvrir la fenêtre de saisie
                        });
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        setGraphic(empty ? null : btn);
                    }
                };
                return cell;
            }
        };
        actionNoteColumn.setCellFactory(cellFactory);
    }

    private void openNoteInputScreen(Inscription inscription) {
        try {

            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/emsi/view/NoteInputView.fxml"));
            Parent root = loader.load();


            Stage dialogStage = new Stage();
            dialogStage.setTitle("Saisir la Note de " + inscription.getEtudiant().getNom());
            dialogStage.initModality(Modality.WINDOW_MODAL);

            dialogStage.initOwner(inscriptionTable.getScene().getWindow());

            Scene scene = new Scene(root);
            dialogStage.setScene(scene);

            NoteInputController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setInscription(inscription);
            dialogStage.showAndWait();
            this.selectedCourse = courseService.findCourseDetailsById(this.selectedCourse.getId());
            loadInscriptionData(); // Recharge les données dans la TableView du CourseDetailController

        } catch (IOException e) {
            System.err.println("Erreur de chargement du dialogue de note.");
            e.printStackTrace();
        }
    }
    @FXML
    private void handleBackToCatalogue() {
        SceneManager.loadScene("CourseCatalogueView.fxml", "LearnFX - Catalogue des Cours");
    }
}