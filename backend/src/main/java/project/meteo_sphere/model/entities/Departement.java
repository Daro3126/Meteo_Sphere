package project.meteo_sphere.model.entities;


import jakarta.persistence.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a department within a region.
 */
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "DEPARTEMENT")
public class Departement {

    @Id
    @Column(name = "id_departement")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idDepartement;

    @Column(name = "nom", unique = true)
    private String nom;

    @ManyToOne
    @JoinColumn(name = "id_region", nullable = false)
    private Region region;

    @OneToMany(mappedBy = "departement", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Station> stations;
}