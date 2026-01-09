package project.meteo_sphere.repositories.region;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import project.meteo_sphere.model.entities.Region;

/**
 * Repository interface for Region entity.
 */
public interface RegionRepository extends JpaRepository<Region, Integer> {


    /**
     * Finds a region by name.
     * @param nom the region name
     * @return Region
     */
    Optional<Region> findByNom(String nom);

    /**
     * Finds a region by id with its departements.
     * @param id the id of the region
     * @return Region with departements
     */
    @Query("SELECT r FROM Region r LEFT JOIN FETCH r.departements WHERE r.idRegion = :id")
    Optional<Region> findByIdWithDepartements(@Param("id") Integer id);

}


