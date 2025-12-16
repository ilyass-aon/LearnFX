package com.emsi.controller;

import com.emsi.model.entity.Inscription;
import com.emsi.service.NoteService;
import com.emsi.service.exception.NoteValidationException;
import com.emsi.service.exception.NoteValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class NoteInputController {

    @FXML private Text courseNameText;
    @FXML private Text studentNameText;
    @FXML private Text currentNoteText;
    @FXML private TextField noteInputField;
    @FXML private Label errorLabel;

    private Inscription inscription;
    private Stage dialogStage;
    private final NoteService noteService = new NoteService();

    /**
     * Initialise la boîte de dialogue avec les données de l'inscription.
     * @param inscription L'inscription pour laquelle saisir la note.
     */
    public void setInscription(Inscription inscription) {
        this.inscription = inscription;

        if (inscription != null) {
            courseNameText.setText(inscription.getCours().getTitre());
            studentNameText.setText(inscription.getEtudiant().getNom());
            currentNoteText.setText(String.format("%.2f", inscription.getNote().getValeur()));
        }
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    @FXML
    private void handleSaveNote() {
        errorLabel.setText("");
        String noteText = noteInputField.getText();

        if (noteText == null || noteText.trim().isEmpty()) {
            errorLabel.setText("Veuillez entrer une valeur pour la note.");
            return;
        }

        try {
            double nouvelleNote = Double.parseDouble(noteText.replace(',', '.'));

            // 1. Appeler le service pour valider et enregistrer la note
            noteService.saisirNoteEtCalculerProgression(inscription.getId(), nouvelleNote);

            // 2. Fermer la fenêtre de dialogue en cas de succès
            dialogStage.close();

            // NOTE IMPORTANTE: Le CourseDetailController devra recharger ses données
            // pour mettre à jour la TableView, ce que nous allons implémenter à l'étape suivante.

        } catch (NumberFormatException e) {
            errorLabel.setText("Format de note invalide. Veuillez entrer un nombre (ex: 15.5).");
        } catch (NoteValidationException e) {
            // Gère la contrainte [0, 20] définie dans le NoteService
            errorLabel.setText(e.getMessage());
        } catch (Exception e) {
            errorLabel.setText("Erreur lors de l'enregistrement : " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }
}