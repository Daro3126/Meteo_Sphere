package project.meteo_sphere.model.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a user in the application.
 * This class is mapped to the "UTILISATEUR" table in the database.
 * It contains basic information: first name, last name, email, and password.
 */

@Entity
@Table(name = "UTILISATEUR")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Utilisateur {

    /** Unique identifier for the user */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_utilisateur")
    private Integer idUtilisateur;

    /** User's last name */
    @Column(name = "nom")
    private String nom;

    /** User's first name */
    @Column(name = "prenom")
    private String prenom;

    /** User's email (unique and mandatory) */
    @Column(name = "mail", unique = true, nullable = false)
    private String mail;

    /** User's password (write-only in JSON) */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;

    /** User's role */
    @Column(name = "role_utilisateur")
    private String roleUtilisateur;

    @Override
    public String toString() {
        return "Utilisateur{" +
                "idUtilisateur=" + idUtilisateur +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", mail='" + mail + '\'' +
                '}';
    }
}
