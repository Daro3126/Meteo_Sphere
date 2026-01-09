package project.meteo_sphere.StationTests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import project.meteo_sphere.model.entities.Station;
import project.meteo_sphere.model.services.station.StationService;
import project.meteo_sphere.repositories.StationRepository;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class StationServiceTest
{

    @Mock
    private StationRepository repository;


    @InjectMocks
    private StationService service;

    @Test
    void testFindByStationId() throws Exception
    {
        Station station = new Station();
        station.setIdStation(3);
        station.setNom("BALAN");

        Mockito.when(repository.findById(3)).thenReturn(Optional.of(station));

        Station result = service.findByStationId(3);

        Assertions.assertEquals("BALAN", result.getNom());
    }

}
