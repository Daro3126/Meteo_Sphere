package project.meteo_sphere.model.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

/**
 * Represents a time period for observations.
 */

@Entity
@Table(name = "PERIODE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Periode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_periode")
    private Integer idPeriode;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @OneToMany(mappedBy = "periode", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Observation> observations;
}
