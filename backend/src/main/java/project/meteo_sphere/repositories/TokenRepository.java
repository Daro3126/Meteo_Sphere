package project.meteo_sphere.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import project.meteo_sphere.model.entities.Token;

import java.util.Optional;

/**
 * Repository for Token entities.
 * Provides standard CRUD operations and a method to find a token by its string.
 * Used in authentication to validate JWTs and support logout functionality.
 */
public interface TokenRepository extends JpaRepository<Token, Integer> {
    Optional<Token> findByToken(String token);
}
