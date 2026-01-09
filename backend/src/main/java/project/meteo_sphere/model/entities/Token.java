package project.meteo_sphere.model.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a JWT token stored in the database.
 * - 'token' stores the JWT string
 * - 'revoked' indicates if the token has been invalidated (logout)
 */
@Entity
@Table(name = "token")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Token {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true)
    private String token;

    private boolean revoked;
}
