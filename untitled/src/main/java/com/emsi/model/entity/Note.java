package com.emsi.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "NOTE")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"inscription"})
@EqualsAndHashCode(exclude = {"inscription"})
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // La valeur finale ou moyenne calculée
    @Column(nullable = false)
    private Double valeur;

    // Relation One-to-One vers Inscription
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscription_id", nullable = false, unique = true)
    private Inscription inscription;

    // Note : Pour la règle de progression basée sur les chapitres,
    // il faudrait une entité de suivi de progression (ProgressionChapitre)
    // mais nous utiliserons pour l'instant le champ `progression` dans Inscription et la note globale.
}