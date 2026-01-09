package project.meteo_sphere.model.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Represents a weather observation record.
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "OBSERVATION")

public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_observation")
    private Integer idObservation;

    @Column(name = "tm") private BigDecimal tm;
    @Column(name = "tx") private BigDecimal tx;
    @Column(name = "tn") private BigDecimal tn;
    @Column(name = "txab") private BigDecimal txab;
    @Column(name = "rr") private BigDecimal rr;
    @Column(name = "rrab") private BigDecimal rrab;
    @Column(name = "etp") private BigDecimal etp;

    @Column(name = "tnab") private Integer tnab;
    @Column(name = "nbjrr10") private Integer nbjrr10;
    @Column(name = "nbjgelee") private Integer nbjgelee;
    @Column(name = "nbjtx30") private Integer nbjtx30;
    @Column(name = "nbjtx35") private Integer nbjtx35;
    @Column(name = "fxiab") private Integer fxiab;
    @Column(name = "nbjff16") private Integer nbjff16;
    @Column(name = "inst") private Integer inst;
    @Column(name = "nbsigma80") private Integer nbsigma80;
    @Column(name = "nbjneig") private Integer nbjneig;
    @Column(name = "umm") private Integer umm;
    @Column(name = "glot") private Integer glot;
    @Column(name = "nbjgrel") private Integer nbjgrel;
    @Column(name = "nbjorag") private Integer nbjorag;
    @Column(name = "nbjbrou") private Integer nbjbrou;

    @ManyToOne
    @JoinColumn(name = "id_station", nullable = false)
    private Station station;

    @ManyToOne
    @JoinColumn(name = "id_periode")
    private Periode periode;
}
