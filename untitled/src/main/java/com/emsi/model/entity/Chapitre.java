package com.emsi.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "CHAPITRE")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"cours"}) // Éviter la boucle avec Cours
@EqualsAndHashCode(exclude = {"cours"})
public class Chapitre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    // important pour la progression
    private Integer ordre;

    // Relation Many-to-One vers Cours
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cours_id", nullable = false)
    private Cours cours;
}