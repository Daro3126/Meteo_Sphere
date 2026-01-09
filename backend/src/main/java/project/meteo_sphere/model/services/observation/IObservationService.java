package project.meteo_sphere.model.services.observation;

import java.util.List;
import java.util.Optional;

import project.meteo_sphere.dto.StatResult;
import project.meteo_sphere.model.entities.Observation;

/**
 * Service interface for managing Observation entities.
 */
public interface IObservationService {

    /**
     * Retrieve an observation by its identifier.
     *
     * @param id the identifier of the observation
     * @return an Optional containing the Observation if found, otherwise empty
     */
    Optional<Observation> getObservationById(Integer id);

    /**
     * Retrieve all observations for a given station.
     *
     * @param idStation the identifier of the station
     * @return list of observations belonging to the specified station
     */
    List<Observation> getByStation(Integer idStation);

    /**
     * Retrieve all observations for a given period.
     *
     * @param idPeriode the identifier of the period
     * @return list of observations belonging to the specified period
     */
    List<Observation> getByPeriode(Integer idPeriode);

    /**
     * Retrieve a single observation for a given station and period.
     *
     * @param idStation the identifier of the station
     * @param idPeriode the identifier of the period
     * @return an Optional containing the Observation if found, otherwise empty
     */
    Optional<Observation> getByStationAndPeriode(Integer idStation, Integer idPeriode);

    /**
     * Retrieve all observations for a given departement.
     *
     * @param idDepartement the identifier of the departement
     * @return list of observations for the specified departement
     */
    List<Observation> getByDepartement(Integer idDepartement);

    /**
     * Compute the average temperature for a given station across available observations.
     *
     * @param idStation the identifier of the station
     * @return the average temperature as Double, or null if not available
     */
    Double getAverageTemperatureByStation(Integer idStation);

    /**
     * Retrieve the maximum recorded temperature for a given station.
     *
     * @param idStation the identifier of the station
     * @return the maximum temperature as Double, or null if not available
     */
    Double getMaxTemperatureByStation(Integer idStation);

    /**
     * Retrieve the minimum recorded temperature for a given station.
     *
     * @param idStation the identifier of the station
     * @return the minimum temperature as Double, or null if not available
     */
    Double getMinTemperatureByStation(Integer idStation);

    /**
     * Retrieve the latest observation for a given station.
     *
     * @param idStation the identifier of the station
     * @return an Optional containing the latest Observation if present
     */
    Optional<Observation> getLatestByStation(Integer idStation);

    /**
     * Find the coldest departement (by average temperature) for a given period.
     *
     * @param idPeriode the identifier of the period
     * @return an Optional containing the StatResult for the coldest departement, or empty if none
     */
    Optional<StatResult> findColdestDepartement(Integer idPeriode);

    /**
     * Find the hottest departement (by average temperature) for a given period.
     *
     * @param idPeriode the identifier of the period
     * @return an Optional containing the StatResult for the hottest departement, or empty if none
     */
    Optional<StatResult> findHottestDepartement(Integer idPeriode);

    /**
     * Find the coldest region (by average temperature) for a given period.
     *
     * @param idPeriode the identifier of the period
     * @return an Optional containing the StatResult for the coldest region, or empty if none
     */
    Optional<StatResult> findColdestRegion(Integer idPeriode);

    /**
     * Find the hottest region (by average temperature) for a given period.
     *
     * @param idPeriode the identifier of the period
     * @return an Optional containing the StatResult for the hottest region, or empty if none
     */
    Optional<StatResult> findHottestRegion(Integer idPeriode);

    /**
     * Compute the average mean temperature (Tm) for a station over a specific period.
     *
     * @param idStation the station identifier
     * @param idPeriode the period identifier
     * @return an Optional Double containing the rounded average Tm if available
     */
    Optional<Double> moyenneTmStationSurPeriode(Integer idStation, Integer idPeriode);

    /**
     * Compute the maximum Tx (max temperature) for a station over a specific period.
     *
     * @param idStation the station identifier
     * @param idPeriode the period identifier
     * @return an Optional Double containing the rounded maximum Tx if available
     */
    Optional<Double> maxTxStationSurPeriode(Integer idStation, Integer idPeriode);

    /**
     * Compute the minimum Tn (min temperature) for a station over a specific period.
     *
     * @param idStation the station identifier
     * @param idPeriode the period identifier
     * @return an Optional Double containing the rounded minimum Tn if available
     */
    Optional<Double> minTnStationSurPeriode(Integer idStation, Integer idPeriode);

    /**
     * Compute the total precipitation (Rr) for a station over a specific period.
     *
     * @param idStation the station identifier
     * @param idPeriode the period identifier
     * @return an Optional Double containing the rounded sum of precipitation
     */
    Optional<Double> totalPluieRrStationSurPeriode(Integer idStation, Integer idPeriode);

    /**
     * Number of heatwave days (canicule) aggregated by region for a given period.
     *
     * @param idPeriode the period identifier
     * @return list of StatResult sorted by descending number of heatwave days
     */
    List<StatResult> nbJoursCaniculeParRegion(Integer idPeriode);

    /**
     * Number of heatwave days (canicule) aggregated by departement for a given period.
     *
     * @param idPeriode the period identifier
     * @return list of StatResult sorted by descending number of heatwave days
     */
    List<StatResult> nbJoursCaniculeParDepartement(Integer idPeriode);

    /**
     * Number of frost days (gel) aggregated by region for a given period.
     *
     * @param idPeriode the period identifier
     * @return list of StatResult sorted by descending number of frost days
     */
    List<StatResult> nbJoursGelParRegion(Integer idPeriode);

    /**
     * Number of frost days (gel) aggregated by departement for a given period.
     *
     * @param idPeriode the period identifier
     * @return list of StatResult sorted by descending number of frost days
     */
    List<StatResult> nbJoursGelParDepartement(Integer idPeriode);
}
