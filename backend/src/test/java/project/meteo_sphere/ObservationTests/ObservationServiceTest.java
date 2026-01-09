package project.meteo_sphere.ObservationTests;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import project.meteo_sphere.model.services.observation.ObservationService;
import project.meteo_sphere.model.entities.Observation;
import project.meteo_sphere.repositories.ObservationRepository;

import java.util.List;
import java.util.Optional;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ObservationServiceTest {

    @Mock
    private ObservationRepository observationRepository;

    @InjectMocks
    private ObservationService observationService;

   
    @Test
    void getObservationById_retourneObservation_quandExiste() {
       
        Observation obs = new Observation();

       
        when(observationRepository.findById(1))
                .thenReturn(Optional.of(obs));

       
        Optional<Observation> result = observationService.getObservationById(1);

       
        assertTrue(result.isPresent(), "L'observation doit être trouvée");
        assertSame(obs, result.get(), "L'observation retournée doit être celle renvoyée par le repository");

       
        verify(observationRepository).findById(1);
    }

   
    @Test
    void getObservationById_retourneVide_quandInexistante() {
       
        when(observationRepository.findById(999))
                .thenReturn(Optional.empty());

   
        Optional<Observation> result = observationService.getObservationById(999);

     
        assertTrue(result.isEmpty(), "Aucune observation ne doit être retournée pour un id inconnu");

      
        verify(observationRepository).findById(999);
    }

   
    @Test
    void getByStation_retourneListeObservation() {
       
        Observation obs1 = new Observation();
        Observation obs2 = new Observation();
        List<Observation> listeSimulee = Arrays.asList(obs1, obs2);

   
        when(observationRepository.findByStation_IdStation(10))
                .thenReturn(listeSimulee);

   
        List<Observation> result = observationService.getByStation(10);

    
        assertEquals(2, result.size(), "On doit obtenir 2 observations pour cette station");
        assertSame(listeSimulee, result, "La liste retournée doit être exactement celle du repository");

      
        verify(observationRepository).findByStation_IdStation(10);
    }

   
    @Test
    void getByPeriode_retourneListeObservation() {
      
        Observation obs1 = new Observation();
        List<Observation> listeSimulee = List.of(obs1);

      
        when(observationRepository.findByPeriode_IdPeriode(5))
                .thenReturn(listeSimulee);

     
        List<Observation> result = observationService.getByPeriode(5);

    
        assertEquals(1, result.size(), "On doit obtenir 1 observation pour cette période");
        assertSame(listeSimulee, result, "La liste retournée doit être exactement celle du repository");

      
        verify(observationRepository).findByPeriode_IdPeriode(5);
    }
}
