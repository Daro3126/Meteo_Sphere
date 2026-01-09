package project.meteo_sphere.ObservationTests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import project.meteo_sphere.repositories.ObservationRepository;
import project.meteo_sphere.model.entities.Observation;
import project.meteo_sphere.model.entities.Station;
import project.meteo_sphere.model.entities.Periode;
import project.meteo_sphere.model.entities.Departement;
import project.meteo_sphere.model.entities.Region;

import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;   

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
class ObservationRepositoryTest {

    @Autowired
    private ObservationRepository observationRepository;

    @Autowired
    private TestEntityManager entityManager;

   
    private Station creerStationComplete(String nomRegion, String nomDep, String nomStation) {
        Region region = new Region();
        region.setNom(nomRegion);
        entityManager.persist(region);

        Departement dep = new Departement();
        dep.setNom(nomDep);
        dep.setRegion(region);
        entityManager.persist(dep);

        Station station = new Station();
        station.setNom(nomStation);
        station.setDepartement(dep);
        entityManager.persist(station);

        return station;
    }

    
    private Periode creerPeriode(LocalDate dateFin) {
        Periode periode = new Periode();
        periode.setDateFin(dateFin);
        entityManager.persist(periode);
        return periode;
    }

    
    @Test
    void findByStation_IdStation_retourneObservationsDeLaBonneStation() {
        Station stationA = creerStationComplete("RegionA", "DepA", "StationA");
        Station stationB = creerStationComplete("RegionB", "DepB", "StationB");

        Periode periode = creerPeriode(LocalDate.of(2020, 1, 1));

        Observation obs1 = new Observation();
        obs1.setStation(stationA);
        obs1.setPeriode(periode);
        entityManager.persist(obs1);

        Observation obs2 = new Observation();
        obs2.setStation(stationA);
        obs2.setPeriode(periode);
        entityManager.persist(obs2);

        Observation obsAutreStation = new Observation();
        obsAutreStation.setStation(stationB);
        obsAutreStation.setPeriode(periode);
        entityManager.persist(obsAutreStation);

        entityManager.flush();

        List<Observation> result = observationRepository.findByStation_IdStation(stationA.getIdStation());

        assertEquals(2, result.size(), "On doit récupérer seulement les observations de stationA");
        assertTrue(result.stream().allMatch(o -> o.getStation().getIdStation().equals(stationA.getIdStation())));
    }

    
    @Test
    void findByPeriode_IdPeriode_retourneObservationsDeLaBonnePeriode() {
        Station station = creerStationComplete("RegionX", "DepX", "StationX");

        Periode periode1 = creerPeriode(LocalDate.of(2020, 1, 1));
        Periode periode2 = creerPeriode(LocalDate.of(2020, 2, 1));

        Observation obs1 = new Observation();
        obs1.setStation(station);
        obs1.setPeriode(periode1);
        entityManager.persist(obs1);

        Observation obs2 = new Observation();
        obs2.setStation(station);
        obs2.setPeriode(periode1);
        entityManager.persist(obs2);

        Observation obsPeriode2 = new Observation();
        obsPeriode2.setStation(station);
        obsPeriode2.setPeriode(periode2);
        entityManager.persist(obsPeriode2);

        entityManager.flush();

        List<Observation> result = observationRepository.findByPeriode_IdPeriode(periode1.getIdPeriode());

        assertEquals(2, result.size(), "On doit récupérer uniquement les observations de la période 1");
        assertTrue(result.stream().allMatch(o -> o.getPeriode().getIdPeriode().equals(periode1.getIdPeriode())));
    }

    
    @Test
    void findMinTemperatureByStation_calculMoyenneTN() {
        Station station = creerStationComplete("RegionM", "DepM", "StationM");
        Periode periode = creerPeriode(LocalDate.of(2020, 3, 1));

        Observation obs1 = new Observation();
        obs1.setStation(station);
        obs1.setPeriode(periode);
        obs1.setTn(BigDecimal.valueOf(10.0));  
        entityManager.persist(obs1);

        Observation obs2 = new Observation();
        obs2.setStation(station);
        obs2.setPeriode(periode);
        obs2.setTn(BigDecimal.valueOf(20.0));  
        entityManager.persist(obs2);

        entityManager.flush();

        Double moyenne = observationRepository.findMinTemperatureByStation(station.getIdStation());

        assertNotNull(moyenne, "La moyenne ne doit pas être nulle");
        assertEquals(15.0, moyenne, 0.0001, "La moyenne des TN (10 et 20) doit être 15");
    }

    
    @Test
    void findLatestByStation_retourneObservationLaPlusRecente() {
        Station station = creerStationComplete("RegionZ", "DepZ", "StationZ");

        Periode periodeAncienne = creerPeriode(LocalDate.of(2020, 1, 1));
        Periode periodeRecente = creerPeriode(LocalDate.of(2020, 5, 1));

        Observation obs1 = new Observation();
        obs1.setStation(station);
        obs1.setPeriode(periodeAncienne);
        entityManager.persist(obs1);

        Observation obs2 = new Observation();
        obs2.setStation(station);
        obs2.setPeriode(periodeRecente);
        entityManager.persist(obs2);

        entityManager.flush();

        var result = observationRepository.findLatestByStation(station.getIdStation());

        assertTrue(result.isPresent(), "On doit trouver une observation");
        assertEquals(periodeRecente.getDateFin(), result.get().getPeriode().getDateFin(),
                "La dernière observation doit être celle avec la date_fin la plus récente");
    }
}
