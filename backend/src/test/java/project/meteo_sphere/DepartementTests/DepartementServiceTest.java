package project.meteo_sphere.DepartementTests;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import project.meteo_sphere.model.entities.Departement;
import project.meteo_sphere.model.services.departement.DepartementService;
import project.meteo_sphere.repositories.DepartementRepository;

@ExtendWith(MockitoExtension.class)
public class DepartementServiceTest {

    @Mock
    private DepartementRepository departementRepository;

    @InjectMocks
    private DepartementService departementService;

    @Test
    void testFindByIdDepartement() throws Exception {
        Departement dep = new Departement();
        dep.setIdDepartement(1);
        dep.setNom("Alpes de haute provence");

        Mockito.when(departementRepository.findById(1)).thenReturn(Optional.of(dep));

        Departement result = departementService.findByIdDepartment(1);
        Assertions.assertEquals("Alpes de haute provence", result.getNom());
    }

    @Test
    void testGetAllDepartement() throws Exception {
        Departement departement1 = new Departement();
        departement1.setIdDepartement(1);
        departement1.setNom("Alpes de haute provence");

        Departement departement2 = new Departement();
        departement2.setIdDepartement(2);
        departement2.setNom("Côte d'or");

        List<Departement> departements = List.of(departement1, departement2);

        Mockito.when(departementRepository.findAll()).thenReturn(departements);

        List<Departement> result = departementService.getAllDepartements();

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.size());
        Assertions.assertTrue(result.stream().anyMatch(d -> d.getNom().equals("Alpes de haute provence")));
        Assertions.assertTrue(result.stream().anyMatch(d -> d.getNom().equals("Côte d'or")));
    }
}
