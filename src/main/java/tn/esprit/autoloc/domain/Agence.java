package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;

@Entity
@Table(name = "agence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Agence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAgence;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String ville;

    @Column(nullable = false, length = 150)
    private String adresse;

    @Column(nullable = false, length = 20)
    private String telephone;

    // Chap. 9 Q11 : nombre d'employés de l'agence
    @Column
    private Integer effectif;


    @OneToMany(mappedBy = "agence", cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JsonIgnoreProperties({"agence", "reservations", "equipments"})
    private List<Vehicule> vehicules = new ArrayList<>();

    @OneToMany(mappedBy = "agence", fetch = FetchType.LAZY)
    @JsonIgnoreProperties("agence")
    private List<Employee> employes = new ArrayList<>();

    // Chap. 9 Q10 : méthodes qui symétrisent la relation Agence/Employee.
    // Employee est le côté propriétaire (clé id_agence) : on met à jour les deux côtés.
    public void addEmploye(Employee employe) {
        employes.add(employe);
        employe.setAgence(this);
    }

    public void removeEmploye(Employee employe) {
        employes.remove(employe);
        employe.setAgence(null);
    }
}
