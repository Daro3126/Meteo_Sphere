package project.meteo_sphere.DepartementTests;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import project.meteo_sphere.model.entities.Departement;
import project.meteo_sphere.model.entities.Region;
import project.meteo_sphere.repositories.DepartementRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class DepartementRepositoryTest {
    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DepartementRepository departementRepository;

    @Test
    void testFindById() {

        Region region = new Region();
        region.setNom("Provence-Alpes-Côte d'Azur");
        entityManager.persistAndFlush(region);

        Departement departement = new Departement();
        departement.setNom("Alpes de haute provence");
        departement.setRegion(region);
        entityManager.persistAndFlush(departement);

        Optional<Departement> found = departementRepository.findById(departement.getIdDepartement());
        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals("Alpes de haute provence", found.get().getNom());

        Optional<Departement> notFound = departementRepository.findById(999);
        Assertions.assertFalse(notFound.isPresent());
    }

    @Test
    void testFindAll() {

        Region region = new Region();
        region.setNom("Provence-Alpes-Côte d'Azur");
        entityManager.persistAndFlush(region);

        Departement departement1 = new Departement();
        departement1.setNom("Alpes de haute provence");
        departement1.setRegion(region);
        entityManager.persistAndFlush(departement1);

        Departement departement2 = new Departement();
        departement2.setNom("Hautes Alpes");
        departement2.setRegion(region);
        entityManager.persistAndFlush(departement2);

        List<Departement> departements = departementRepository.findAll();
        Assertions.assertEquals(2, departements.size());
        Assertions.assertTrue(departements.stream().anyMatch(d -> d.getNom().equals("Alpes de haute provence")));
        Assertions.assertTrue(departements.stream().anyMatch(d -> d.getNom().equals("Hautes Alpes")));

    }
}
