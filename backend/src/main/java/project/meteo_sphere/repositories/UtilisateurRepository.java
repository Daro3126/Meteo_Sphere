package project.meteo_sphere.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import io.micrometer.common.lang.NonNull;
import project.meteo_sphere.model.entities.Utilisateur;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Utilisateur entity
 */
@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {

    /**
     * Finds an user by its mail
     * @param mail Mail of the user
     * @return Optional user as it might not exist
     */
    Optional<Utilisateur> findByMail(String mail);

    /**
     * Finds an user by its id
     * @param id Id of the user
     * @return Optional user as it might not exist
     */
    Optional<Utilisateur> findById(Integer id);

    /**
     * Verifies if an user exists by its mail
     * @param mail Mail of the user
     * @return true if the usr exists
     */
    boolean existsByMail(String mail);

    /**
     * Gets all user in the database
     * 
     * @NonNull Returns an empty list if there are no users in the database
     */
    @NonNull
    List<Utilisateur> findAll();
}
