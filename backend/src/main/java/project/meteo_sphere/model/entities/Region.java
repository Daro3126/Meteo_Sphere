package project.meteo_sphere.model.entities;

import jakarta.persistence.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

/**
 * Represents a geographical region.
 */
@Entity
@Table(name = "REGION")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Region {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_region")
    private Integer idRegion;

    @Column(name = "nom", unique = true)
    private String nom;

    @OneToMany(mappedBy = "region", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Departement> departements;

    @Override
    public String toString() {
        return "Region{" +
                "idRegion=" + idRegion +
                ", nom='" + nom + '\'' +
                ", departementsCount=" + (departements != null ? departements.size() : 0) +
                '}';
    }
}
