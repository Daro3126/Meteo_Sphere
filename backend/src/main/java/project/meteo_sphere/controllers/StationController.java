package project.meteo_sphere.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import project.meteo_sphere.model.entities.Station;
import project.meteo_sphere.model.services.station.IStationService;

import java.util.List;

@RestController
@RequestMapping("/stations")
public class StationController {

    @Autowired
    private IStationService service;

    /**
     * Gets a station by its ID.
     * 
     * @param id the ID of the station
     * @return ResponseEntity containing the station if found, or 404 if not found
     */
            @Operation(summary = "Gets a station by its ID.")

    @GetMapping("/{id}")
    public ResponseEntity<Station> findByStationId(@PathVariable Integer id) {
        Station station = this.service.findByStationId(id);

        if (station != null) {
            return ResponseEntity.ok(station);
        } else {
            return ResponseEntity.notFound().build();
        }

    }

    /**
     * Gets all stations.
     * 
     * @return ResponseEntity containing the list of all stations
     */
            @Operation(summary = "Gets all stations")
    @GetMapping
    public ResponseEntity<Iterable<Station>> findAll() {
        List<Station> stations = this.service.findAllStations();

        return ResponseEntity.ok(stations);
    }

}
