package com.emsi.controller;

import com.emsi.dao.impl.GenericDaoImpl;
import com.emsi.model.entity.Cours;
import com.emsi.model.entity.Etudiant;
import com.emsi.model.entity.Inscription;
import com.emsi.model.entity.Chapitre;
import com.emsi.service.CourseService;
import com.emsi.service.EtudiantService;
import com.emsi.service.InscriptionService;
import com.emsi.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import com.emsi.App;
import javafx.util.StringConverter;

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

    @FXML private TextField newChapterTitleField;
    @FXML private TextField newChapterOrderField;
    @FXML private ComboBox<Etudiant> availableStudentsComboBox;

    private Cours selectedCourse;
    private final CourseService courseService = new CourseService();
    private final EtudiantService etudiantService = new EtudiantService();
    private final GenericDaoImpl<Chapitre> chapitreDao = new GenericDaoImpl<>(Chapitre.class);
    private final InscriptionService inscriptionService = new InscriptionService();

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
        loadAvailableStudents();
    }

    // Etudiants qui ne sont pas encore inscrits
    private void loadAvailableStudents() {
        // 1. Récupérer tous les étudiants
        List<Etudiant> allStudents = new GenericDaoImpl<>(Etudiant.class).findAll();

        // 2. Récupérer les IDs des étudiants déjà inscrits
        Set<Long> enrolledIds = selectedCourse.getInscriptions().stream()
                .map(i -> i.getEtudiant().getId())
                .collect(Collectors.toSet());

        // 3. Filtrer et afficher dans la ComboBox
        List<Etudiant> available = allStudents.stream()
                .filter(e -> !enrolledIds.contains(e.getId()))
                .collect(Collectors.toList());

        availableStudentsComboBox.setItems(FXCollections.observableArrayList(available));

        // Configurer l'affichage du nom dans la ComboBox
        availableStudentsComboBox.setConverter(new StringConverter<Etudiant>() {
            @Override
            public String toString(Etudiant e) { return (e == null) ? "" : e.getNom(); }
            @Override
            public Etudiant fromString(String s) { return null; }
        });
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
        inscriptionTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && inscriptionTable.getSelectionModel().getSelectedItem() != null) {
                Inscription selected = inscriptionTable.getSelectionModel().getSelectedItem();
                openStudentProfile(selected.getEtudiant().getId());
            }
        });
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

    private void openStudentProfile(Long etudiantId) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/emsi/view/StudentProfileView.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Profil de l'étudiant");
            stage.initModality(Modality.APPLICATION_MODAL);

            StudentProfileController controller = loader.getController();
            controller.setDialogStage(stage);
            controller.setEtudiant(etudiantId);

            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ajouter un chapitre.
    @FXML
    private void handleAddChapter() {
        try {
            String title = newChapterTitleField.getText();
            String orderStr = newChapterOrderField.getText();

            if (title.isEmpty() || orderStr.isEmpty()) return;

            int order = Integer.parseInt(orderStr);

            //  Création de l'objet (Liaison BD via Hibernate)
            Chapitre newChapter = new Chapitre();
            newChapter.setTitre(title);
            newChapter.setOrdre(order);
            newChapter.setCours(selectedCourse); // Liaison avec le cours actuel

            // Sauvegarde en base de données
            new GenericDaoImpl<>(Chapitre.class).save(newChapter);

            // Rafraîchir l'interface
            refreshCourseData();

            // Nettoyage des champs
            newChapterTitleField.clear();
            newChapterOrderField.clear();

        } catch (NumberFormatException e) {
            System.err.println("L'ordre doit être un nombre.");
        }
    }

    // inscrire un Etudiant
    @FXML
    private void handleEnrollStudent() {
        Etudiant selectedEtudiant = availableStudentsComboBox.getValue();

        if (selectedEtudiant != null) {
            // Liaison BD via le Service (qui utilise le DAO)
            inscriptionService.inscrireEtudiant(selectedEtudiant.getId(), selectedCourse.getId());

            // Rafraîchir l'interface
            refreshCourseData();
            loadAvailableStudents();
        }
    }
    private void refreshCourseData() {
        // On recharge le cours depuis la BD pour avoir les dernières listes (chapitres/inscrits)
        this.selectedCourse = courseService.findCourseDetailsById(selectedCourse.getId());

        loadChapterData();      // Met à jour chapterTable
        loadInscriptionData();  // Met à jour inscriptionTable
    }
}