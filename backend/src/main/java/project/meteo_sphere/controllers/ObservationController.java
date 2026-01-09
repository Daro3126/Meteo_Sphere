package project.meteo_sphere.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import project.meteo_sphere.model.entities.Observation;
import project.meteo_sphere.model.services.observation.IObservationService;
import project.meteo_sphere.dto.StatResult;
import org.springframework.http.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/observations")
public class ObservationController {

    @Autowired
    private IObservationService observationService;

    @Operation(summary = "Get observation by Id")
    @GetMapping("/{id}")
    public ResponseEntity<?> getObservationById(@PathVariable Integer id) {
        try {
            Optional<Observation> obs = observationService.getObservationById(id);
            if (obs.isPresent()) {
                return ResponseEntity.ok(obs.get());
            } else {
                return ResponseEntity.status(404).body("Observation not found");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Internal server error: " + e.getMessage());
        }
    }

    @Operation(summary = "Get observation by station")
    @GetMapping("/station/{idStation}")
    public ResponseEntity<?> getObservationsByStation(@PathVariable Integer idStation) {
        try {
            List<Observation> observations = observationService.getByStation(idStation);
            if (observations != null && !observations.isEmpty()) {
                return ResponseEntity.ok(observations);
            } else {
                return ResponseEntity.status(404).body("Aucune observation trouvée pour cette station");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur interne du serveur : " + e.getMessage());
        }
    }

    @Operation(summary = "Get observation by period")
    @GetMapping("/periode/{idPeriode}")
    public ResponseEntity<?> getObservationsByPeriode(@PathVariable Integer idPeriode) {
        try {
            List<Observation> observations = observationService.getByPeriode(idPeriode);
            if (observations != null && !observations.isEmpty()) {
                return ResponseEntity.ok(observations);
            } else {
                return ResponseEntity.status(404).body("Aucune observation trouvée pour cette période");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur interne du serveur : " + e.getMessage());
        }
    }

    @Operation(summary = "Get observation by period and station")
    @GetMapping("/station/{idStation}/periode/{idPeriode}")
    public ResponseEntity<?> getObservationsByStationAndPeriode(
            @PathVariable Integer idStation,
            @PathVariable Integer idPeriode) {
        try {
            Optional<Observation> observation = observationService.getByStationAndPeriode(idStation, idPeriode);
            if (observation.isPresent()) {
                return ResponseEntity.ok(observation.get());
            } else {
                return ResponseEntity.status(404)
                        .body("Aucune observation trouvée pour cette période et cette station");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur interne du serveur : " + e.getMessage());
        }
    }

    @Operation(summary = "Get observation by departement")
    @GetMapping("/departement/{idDepartement}")
    public ResponseEntity<?> getObservationsByDepartement(@PathVariable Integer idDepartement) {
        try {
            List<Observation> observations = observationService.getByDepartement(idDepartement);
            if (observations != null && !observations.isEmpty()) {
                return ResponseEntity.ok(observations);
            } else {
                return ResponseEntity.status(404).body("Aucune observation trouvée pour ce departement");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur interne du serveur : " + e.getMessage());
        }
    }

    @Operation(summary = "Get temperature moyenne by station")
    @GetMapping("/station/{idStation}/moyennetemperature/moyenne")
    public ResponseEntity<?> getAverageTemperatureByStation(@PathVariable Integer idStation) {
        try {
            Double moyenne = observationService.getAverageTemperatureByStation(idStation);
            if (moyenne != null) {
                return ResponseEntity.ok(moyenne);
            } else {
                return ResponseEntity.status(404).body("Aucune donnée trouvée pour cette station");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur interne du serveur : " + e.getMessage());
        }
    }

    @Operation(summary = "Get temperature min by station")
    @GetMapping("/station/{idStation}/moyennetemperature/minimal")
    public ResponseEntity<?> getMinTemperatureByStation(@PathVariable Integer idStation) {
        try {
            Double moyenne = observationService.getMinTemperatureByStation(idStation);
            if (moyenne != null) {
                return ResponseEntity.ok(moyenne);
            } else {
                return ResponseEntity.status(404).body("Aucune donnée trouvée pour cette station");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur interne du serveur : " + e.getMessage());
        }
    }

    @Operation(summary = "Get temperature max by station")
    @GetMapping("/station/{idStation}/moyennetemperature/maximal")
    public ResponseEntity<?> getMaxTemperatureByStation(@PathVariable Integer idStation) {
        try {
            Double moyenne = observationService.getMaxTemperatureByStation(idStation);
            if (moyenne != null) {
                return ResponseEntity.ok(moyenne);
            } else {
                return ResponseEntity.status(404).body("Aucune donnée trouvée pour cette station");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur interne du serveur : " + e.getMessage());
        }
    }

    @Operation(summary = "Get latest observation by station")
    @GetMapping("/station/{idStation}/latest")
    public ResponseEntity<?> getLatestObservationByStation(@PathVariable Integer idStation) {
        try {
            Optional<Observation> latest = observationService.getLatestByStation(idStation);
            if (latest.isPresent()) {
                return ResponseEntity.ok(latest.get());
            } else {
                return ResponseEntity.status(404).body("Aucune observation trouvée pour cette station");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erreur interne du serveur : " + e.getMessage());
        }
    }


    
    @Operation(summary = "Get coldest departement")
    @GetMapping("/stats/departement/coldest")
public ResponseEntity<?> coldestDepartement(@RequestParam Integer idPeriode) {
    return observationService.findColdestDepartement(idPeriode)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NO_CONTENT).build());
}

    @Operation(summary = "Get hottest departement")
@GetMapping("/stats/departement/hottest")
public ResponseEntity<?> hottestDepartement(@RequestParam Integer idPeriode) {
    return observationService.findHottestDepartement(idPeriode)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NO_CONTENT).build());
}

    @Operation(summary = "Get coldest region")
@GetMapping("/stats/region/coldest")
public ResponseEntity<?> coldestRegion(@RequestParam Integer idPeriode) {
    return observationService.findColdestRegion(idPeriode)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NO_CONTENT).build());
}

    @Operation(summary = "Get hottest region")
@GetMapping("/stats/region/hottest")
public ResponseEntity<?> hottestRegion(@RequestParam Integer idPeriode) {
    return observationService.findHottestRegion(idPeriode)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NO_CONTENT).build());
}

@GetMapping("/stats/station/moyenne-tm")
public ResponseEntity<?> moyenneTmStation(
        @RequestParam Integer idStation, @RequestParam Integer idPeriode) {
    return observationService.moyenneTmStationSurPeriode(idStation, idPeriode)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NO_CONTENT).build());
}

@GetMapping("/stats/station/max-tx")
public ResponseEntity<?> maxTxStation(
        @RequestParam Integer idStation, @RequestParam Integer idPeriode) {
    return observationService.maxTxStationSurPeriode(idStation, idPeriode)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NO_CONTENT).build());
}

@GetMapping("/stats/station/min-tn")
public ResponseEntity<?> minTnStation(
        @RequestParam Integer idStation, @RequestParam Integer idPeriode) {
    return observationService.minTnStationSurPeriode(idStation, idPeriode)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NO_CONTENT).build());
}

@GetMapping("/stats/station/total-rr")
public ResponseEntity<?> totalRrStation(
        @RequestParam Integer idStation, @RequestParam Integer idPeriode) {
    return observationService.totalPluieRrStationSurPeriode(idStation, idPeriode)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NO_CONTENT).build());
}

@GetMapping("/stats/region/canicule")
public ResponseEntity<List<StatResult>> caniculeParRegion(@RequestParam Integer idPeriode) {
    return ResponseEntity.ok(observationService.nbJoursCaniculeParRegion(idPeriode));
}

@GetMapping("/stats/departement/canicule")
public ResponseEntity<List<StatResult>> caniculeParDepartement(@RequestParam Integer idPeriode) {
    return ResponseEntity.ok(observationService.nbJoursCaniculeParDepartement(idPeriode));
}

@GetMapping("/stats/region/gel")
public ResponseEntity<List<StatResult>> gelParRegion(@RequestParam Integer idPeriode) {
    return ResponseEntity.ok(observationService.nbJoursGelParRegion(idPeriode));
}

@GetMapping("/stats/departement/gel")
public ResponseEntity<List<StatResult>> gelParDepartement(@RequestParam Integer idPeriode) {
    return ResponseEntity.ok(observationService.nbJoursGelParDepartement(idPeriode));
}



}
