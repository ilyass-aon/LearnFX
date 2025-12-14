package com.emsi.service;

import com.emsi.dao.impl.InscriptionDaoImpl;
import com.emsi.dao.impl.NoteDaoImpl;
import com.emsi.model.entity.Inscription;
import com.emsi.model.entity.Note;
import com.emsi.service.exception.NoteValidationException;
import java.util.Optional;

public class NoteService {

    private final NoteDaoImpl noteDao = new NoteDaoImpl();
    private final InscriptionDaoImpl inscriptionDao = new InscriptionDaoImpl();

    /**
     * Applique la note et met à jour la progression d'une inscription.
     * @param inscriptionId L'ID de l'inscription concernée.
     * @param nouvelleValeur La nouvelle valeur de la note (entre 0 et 20).
     * @return L'inscription mise à jour.
     */
    public Inscription saisirNoteEtCalculerProgression(Long inscriptionId, double nouvelleValeur) {

        // Validation de la note
        if (nouvelleValeur < 0 || nouvelleValeur > 20) {
            throw new NoteValidationException(
                    "La valeur de la note doit être comprise entre 0 et 20. (Reçu : " + nouvelleValeur + ")"
            );
        }

        //  Récupération de l'inscription et de la note associée
        Optional<Inscription> inscriptionOpt = inscriptionDao.findById(inscriptionId);

        if (inscriptionOpt.isEmpty()) {
            throw new IllegalArgumentException("Inscription non trouvée avec l'ID: " + inscriptionId);
        }

        Inscription inscription = inscriptionOpt.get();
        Note note = inscription.getNote(); // Récupère la note via la relation One-to-One

        if (note == null) {
            note = new Note();
            note.setInscription(inscription);
        }

        // Mise a jour de la note
        note.setValeur(nouvelleValeur);
        noteDao.save(note);

        // 4. Calcul la Progression
        double progressionCalculee = calculerProgressionSelonNote(nouvelleValeur);
        inscription.setProgression(progressionCalculee);

        // 5. Sauvegarde de lninscription  (progression)
        return inscriptionDao.save(inscription);
    }

    /**
     * Logique simplifiée pour l'application du projet.
     * La "progression" est souvent un % d'achèvement, indépendante de la note.
     * Si la règle est stricte sur les chapitres, il faudrait modifier ceci.
     */
    private double calculerProgressionSelonNote(double note) {
        if (note >= 10.0) {
            return 100.0;
        }
        return (note / 20.0) * 100.0;
    }

    // Ajoutez ici des méthodes pour récupérer les notes d'un cours, d'un étudiant, etc.
}