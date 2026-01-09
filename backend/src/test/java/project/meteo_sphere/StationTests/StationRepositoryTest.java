package project.meteo_sphere.StationTests;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import project.meteo_sphere.model.entities.Departement;
import project.meteo_sphere.model.entities.Region;
import project.meteo_sphere.model.entities.Station;
import project.meteo_sphere.repositories.StationRepository;

import java.util.Optional;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class StationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StationRepository repository;

    @Test
    public void testFindById() {
        Region region = new Region();
        region.setNom("Auvergne-Rhône-Alpes");
        entityManager.persistAndFlush(region);

        Departement departement = new Departement();
        departement.setNom("Ain");
        departement.setRegion(region); 
        entityManager.persistAndFlush(departement);

        Station station = new Station();
        station.setNom("BELLEGARDE");
        station.setDepartement(departement); 
        
        entityManager.persistAndFlush(station);

        Optional<Station> found = repository.findById(station.getIdStation());
        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals("BELLEGARDE", found.get().getNom());
        Assertions.assertEquals("Ain", found.get().getDepartement().getNom());
    }
}
