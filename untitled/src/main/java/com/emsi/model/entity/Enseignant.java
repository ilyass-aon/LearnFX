package com.emsi.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ENSEIGNANT")
@Data // Fournit Getters, Setters, toString, equals et hashCode
@NoArgsConstructor
@AllArgsConstructor
public class Enseignant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // Nous ajouterons la liste des Cours enseignés plus tard (One-to-Many)
}