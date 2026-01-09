package project.meteo_sphere.model.services.station;

import project.meteo_sphere.model.entities.Station;

import java.util.List;

public interface IStationService {

    /**
     * Finds a station by its identifier.
     * @param id the station identifier
     * @return The Station
     */
    Station findByStationId(Integer id);

    /**
     * Retrieves all stations.
     * @return A list of all Stations
     */
    List<Station> findAllStations();
}
