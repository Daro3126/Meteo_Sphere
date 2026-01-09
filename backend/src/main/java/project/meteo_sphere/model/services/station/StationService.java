package project.meteo_sphere.model.services.station;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import project.meteo_sphere.model.entities.Station;
import project.meteo_sphere.repositories.StationRepository;

import java.util.List;

@Service
public class StationService implements IStationService {

    private final StationRepository repository;

    public StationService(StationRepository repository) {
        this.repository = repository;
    }


    @Async
    public Station findByStationId(Integer id) {
        Station station = repository.findById(id).orElse(null);

        return station;
    }


    @Async
    public List<Station> findAllStations() {
        List<Station> stations = repository.findAll();

        return stations;
    }
}
