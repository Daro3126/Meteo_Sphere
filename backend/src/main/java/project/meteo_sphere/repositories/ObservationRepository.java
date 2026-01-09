package project.meteo_sphere.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;

import io.lettuce.core.dynamic.annotation.Param;
import project.meteo_sphere.model.entities.Observation;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing Observation entities.
 */
@Repository
public interface ObservationRepository extends JpaRepository<Observation, Integer> {

    /**
     * Find an observation by its ID.
     */
    Optional<Observation> findById(Integer id);

    /**
     * Find all observations by station.
     */
    List<Observation> findByStation_IdStation(Integer idStation);

    /**
     * Find all observations by period.
     */

    List<Observation> findByPeriode_IdPeriode(Integer idPeriode);
    
    /**
     * Find an observation by station and period.
     */
    Optional<Observation> findByPeriode_IdPeriodeAndStation_IdStation(Integer idPeriode, Integer idStation);


   
    /**
     * Find all observations with related entities by period ID.
     * @param idPeriode  The ID of the period
     * @return List of Observations with related entities loaded
     */
    @EntityGraph(attributePaths = {
        "station",
        "station.departement",
        "station.departement.region",
        "periode"
    })
    List<Observation> findAllByPeriode_IdPeriode(Integer idPeriode);

    
    /**
     * Find all observations by station ID and period ID.
     * @param idStation  The ID of the station
     * @param idPeriode  The ID of the period
     * @return List of Observations
     */
    List<Observation> findAllByStation_IdStationAndPeriode_IdPeriode(Integer idStation, Integer idPeriode);



    /**
     * Find all observations by department ID.
     */
    @Query("SELECT o FROM Observation o WHERE o.station.departement.idDepartement = :idDepartement")
    List<Observation> findByDepartement_IdDepartement(@Param("idDepartement") Integer idDepartement);


    /**
     * Obtain the average temperature for a station.
     * @param idStation  The ID of the station
     * @return The average temperature
     */
    @Query("SELECT AVG(o.tm) FROM Observation o WHERE o.station.idStation = :idStation")
    Double findAverageTemperatureByStation(@Param("idStation") Integer idStation);

    /**
     * Obtain the average maximum temperature for a station.
     * @param idStation  The ID of the station
     * @return The average maximum temperature
     */
    @Query("SELECT AVG(o.tx) FROM Observation o WHERE o.station.idStation = :idStation")
    Double findMaxTemperatureByStation(@Param("idStation") Integer idStation);


    /**
     * Obtain the average minimum temperature for a station.
     * @param idStation  The ID of the station
     * @return The average minimum temperature
     */
    @Query("SELECT AVG(o.tn) FROM Observation o WHERE o.station.idStation = :idStation")
    Double findMinTemperatureByStation(@Param("idStation") Integer idStation);

     /**
     * Obtain the latest observation for a station.
     */
    @Query("SELECT o FROM Observation o WHERE o.station.idStation = :idStation " +
            "ORDER BY o.periode.dateFin DESC LIMIT 1")
    Optional<Observation> findLatestByStation(@Param("idStation") Integer idStation);

}
