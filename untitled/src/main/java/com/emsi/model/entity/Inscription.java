package com.emsi.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "INSCRIPTION", uniqueConstraints = {
        // un etudiant unique par cours
        @UniqueConstraint(columnNames = {"etudiant_id", "cours_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"etudiant", "cours"})
@EqualsAndHashCode(exclude = {"etudiant", "cours"})
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cours_id", nullable = false)
    private Cours cours;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    // Suivi de la date d'inscription
    private LocalDateTime dateInscription = LocalDateTime.now();

    // Champ pour stocker l'état de validation des chapitres
    private Double progression = 0.0; // Pourcentage de progression

    // Relation One-to-One ou One-to-Many vers Note (Nous optons pour One-to-One pour la "note globale")
    @OneToOne(mappedBy = "inscription", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false)
    private Note note;
}