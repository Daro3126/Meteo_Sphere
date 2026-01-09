package project.meteo_sphere.RegionTests;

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
import project.meteo_sphere.repositories.region.RegionRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class RegionRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RegionRepository regionRepository;

    @Test
    void testFindById() {
        Region region = new Region();
        region.setNom("Occitanie");
        entityManager.persistAndFlush(region);

        Optional<Region> found = regionRepository.findById(region.getIdRegion());
        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals("Occitanie", found.get().getNom());

        Optional<Region> notFound = regionRepository.findById(999);
        Assertions.assertFalse(notFound.isPresent());
    }


    @Test
    void testFindByNom() {
        Region region = new Region();
        region.setNom("Occitanie");
        entityManager.persistAndFlush(region);

        Optional<Region> found = regionRepository.findByNom("Occitanie");
        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals("Occitanie", found.get().getNom());

        Optional<Region> notFound = regionRepository.findByNom("Inexistante");
        Assertions.assertFalse(notFound.isPresent());

    }

    @Test
    void testFindByIdWithDepartements() {
        Region region = new Region();
        region.setNom("Occitanie");
        
        Departement dept1 = new Departement();
        dept1.setNom("Gard");
        dept1.setRegion(region);
        
        Departement dept2 = new Departement();
        dept2.setNom("Hérault");
        dept2.setRegion(region);

        List<Departement> departements = List.of(dept1, dept2);
        region.setDepartements(departements);


        entityManager.persistAndFlush(region);
        entityManager.persistAndFlush(dept1);
        entityManager.persistAndFlush(dept2);


        Optional<Region> found = regionRepository.findByIdWithDepartements(region.getIdRegion());
        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals("Occitanie", found.get().getNom());
        Assertions.assertEquals(2, found.get().getDepartements().size());
        Assertions.assertTrue(found.get().getDepartements().stream().anyMatch(d -> d.getNom().equals("Gard")));
        Assertions.assertTrue(found.get().getDepartements().stream().anyMatch(d -> d.getNom().equals("Hérault")));

        Optional<Region> notFound = regionRepository.findByIdWithDepartements(999);
        Assertions.assertFalse(notFound.isPresent());
    }


    @Test
    void testFindAll() {
        Region region1 = new Region();
        region1.setNom("Occitanie");
        entityManager.persistAndFlush(region1);

        Region region2 = new Region();
        region2.setNom("Île-de-France");
        entityManager.persistAndFlush(region2);

        List<Region> regions = regionRepository.findAll();
        Assertions.assertEquals(2, regions.size());
        Assertions.assertTrue(regions.stream().anyMatch(r -> r.getNom().equals("Occitanie")));
        Assertions.assertTrue(regions.stream().anyMatch(r -> r.getNom().equals("Île-de-France")));
    }

    @Test
    void testCreateRegion() {
        Region region = new Region();
        region.setNom("Occitanie");

        Region savedRegion = regionRepository.save(region);
        Assertions.assertNotNull(savedRegion.getIdRegion());

        Optional<Region> found = regionRepository.findById(savedRegion.getIdRegion());
        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals("Occitanie", found.get().getNom());
    }

    @Test
    void testDeleteRegion() {
        Region region = new Region();
        region.setNom("Occitanie");
        entityManager.persistAndFlush(region);

        regionRepository.delete(region);

        Optional<Region> found = regionRepository.findById(region.getIdRegion());
        Assertions.assertFalse(found.isPresent());
    }   
}