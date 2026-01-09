package project.meteo_sphere.UtilisateurTests;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import project.meteo_sphere.model.entities.Utilisateur;
import project.meteo_sphere.model.services.utilisateur.UtilisateurService;
import project.meteo_sphere.repositories.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
public class UtilisateurServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UtilisateurService utilisateurService;

    @Test
    void testAddUtilisateur() {

        Utilisateur utilisateur1 = new Utilisateur();
        utilisateur1.setIdUtilisateur(1);
        utilisateur1.setPrenom("John");
        utilisateur1.setNom("Doe");
        utilisateur1.setMail("john.doe@mail.test");
        utilisateur1.setMotDePasse("trustN01");
        utilisateur1.setRoleUtilisateur("ADMIN");

        Utilisateur utilisateur2 = new Utilisateur();
        utilisateur2.setIdUtilisateur(2);
        utilisateur2.setPrenom("Jane");
        utilisateur2.setNom("Doe");
        utilisateur2.setMail("jane.doe@mail.test");
        utilisateur2.setMotDePasse("trustN01");
        utilisateur2.setRoleUtilisateur("ADMIN");

        Mockito.when(utilisateurRepository.existsByMail("john.doe@mail.test")).thenReturn(false);
        Mockito.when(utilisateurRepository.existsByMail("jane.doe@mail.test")).thenReturn(true);

        Mockito.when(passwordEncoder.encode("trustN01")).thenReturn("ENCODED");

        Mockito.when(utilisateurRepository.save(utilisateur1)).thenReturn(utilisateur1);

        Utilisateur result = utilisateurService.addUtilisateur(utilisateur1);

        Assertions.assertEquals("john.doe@mail.test", result.getMail());
        Assertions.assertEquals("ENCODED", result.getMotDePasse());
        Mockito.verify(utilisateurRepository).existsByMail("john.doe@mail.test");
        Mockito.verify(utilisateurRepository).save(utilisateur1);

        Assertions.assertThrowsExactly(IllegalArgumentException.class, () -> {
            utilisateurService.addUtilisateur(utilisateur2);
        });
    }

    @Test
    void testGetUtilisateurById() throws Exception {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(1);
        utilisateur.setPrenom("John");
        utilisateur.setNom("Doe");
        utilisateur.setMail("john.doe@mail.test");
        utilisateur.setMotDePasse("trustN01");
        utilisateur.setRoleUtilisateur("ADMIN");

        Mockito.when(utilisateurRepository.findById(1)).thenReturn(Optional.of(utilisateur));

        Utilisateur result = utilisateurService.getUtilisateurById(1);
        Assertions.assertEquals(1, result.getIdUtilisateur());
        Assertions.assertEquals("John", result.getPrenom());
        Assertions.assertEquals("Doe", result.getNom());
        Assertions.assertEquals("john.doe@mail.test", result.getMail());
        Assertions.assertEquals("ADMIN", result.getRoleUtilisateur());

        Assertions.assertThrowsExactly(IllegalArgumentException.class, () -> {
            utilisateurService.getUtilisateurById(999);
        });
    }

    @Test
    void testGetUtilisateurByMail() throws Exception {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setIdUtilisateur(1);
        utilisateur.setPrenom("John");
        utilisateur.setNom("Doe");
        utilisateur.setMail("john.doe@mail.test");
        utilisateur.setMotDePasse("trustN01");
        utilisateur.setRoleUtilisateur("ADMIN");

        Mockito.when(utilisateurRepository.findByMail("john.doe@mail.test")).thenReturn(Optional.of(utilisateur));

        Utilisateur result = utilisateurService.getUtilisateurByMail("john.doe@mail.test");
        Assertions.assertEquals(1, result.getIdUtilisateur());
        Assertions.assertEquals("John", result.getPrenom());
        Assertions.assertEquals("Doe", result.getNom());
        Assertions.assertEquals("john.doe@mail.test", result.getMail());
        Assertions.assertEquals("ADMIN", result.getRoleUtilisateur());

        Assertions.assertThrowsExactly(IllegalArgumentException.class, () -> {
            utilisateurService.getUtilisateurByMail("jane.doe@mail.test");
        });
    }

    @Test
    void testGetAllUtilisateurs() throws Exception {
        Utilisateur utilisateur1 = new Utilisateur();
        utilisateur1.setIdUtilisateur(1);
        utilisateur1.setPrenom("John");
        utilisateur1.setNom("Doe");
        utilisateur1.setMail("john.doe@mail.test");
        utilisateur1.setMotDePasse("trustN01");
        utilisateur1.setRoleUtilisateur("USER");

        Utilisateur utilisateur2 = new Utilisateur();
        utilisateur2.setIdUtilisateur(2);
        utilisateur2.setPrenom("Jane");
        utilisateur2.setNom("Doe");
        utilisateur2.setMail("jane.doe@mail.test");
        utilisateur2.setMotDePasse("trustN01");
        utilisateur2.setRoleUtilisateur("ADMIN");

        List<Utilisateur> utilisateurs = List.of(utilisateur1, utilisateur2);

        Mockito.when(utilisateurRepository.findAll()).thenReturn(utilisateurs);

        List<Utilisateur> result = utilisateurService.getAllUtilisateurs();

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.size());
        Assertions.assertTrue(result.stream().anyMatch(u -> u.getMail().equals("john.doe@mail.test")));
        Assertions.assertTrue(result.stream().anyMatch(u -> u.getMail().equals("jane.doe@mail.test")));
    }

    @Test
    void testUpdateUtilisateur() {
        Utilisateur old = new Utilisateur();
        old.setIdUtilisateur(1);
        old.setPrenom("John");
        old.setNom("Doe");
        old.setMail("john.doe@mail.test");
        old.setMotDePasse("password1234");
        old.setRoleUtilisateur("USER");

        Utilisateur updated = new Utilisateur();
        updated.setPrenom("Jane");
        updated.setNom("Dah");
        updated.setMotDePasse("trustN01");

        Mockito.when(utilisateurRepository.findById(1)).thenReturn(Optional.of(old));
        Mockito.when(utilisateurRepository.findById(2)).thenReturn(Optional.empty());

        Mockito.when(passwordEncoder.encode("trustN01")).thenReturn("ENCODED");

        Mockito.when(utilisateurRepository.save(old)).thenReturn(old);

        Utilisateur result = utilisateurService.updateUtilisateur(1, updated);

        Assertions.assertEquals("Jane", result.getPrenom());
        Assertions.assertEquals("Dah", result.getNom());
        Assertions.assertEquals("john.doe@mail.test", result.getMail());
        Assertions.assertEquals("ENCODED", result.getMotDePasse());
        Assertions.assertEquals("USER", result.getRoleUtilisateur());

        Mockito.verify(utilisateurRepository).save(old);

        Assertions.assertThrowsExactly(IllegalArgumentException.class, () -> {
            utilisateurService.updateUtilisateur(2, updated);
        });
    }

    @Test
    void testDeleteUtilisateur() {
        Mockito.when(utilisateurRepository.existsById(1)).thenReturn(true);

        utilisateurService.deleteUtilisateur(1);

        Mockito.verify(utilisateurRepository).deleteById(1);
    }

    @Test
    void testDeleteUtilisateurNotFound() {
        Mockito.when(utilisateurRepository.existsById(1)).thenReturn(false);
    
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            utilisateurService.deleteUtilisateur(1);
        });

        Mockito.verify(utilisateurRepository, Mockito.never()).deleteById(1);
    }
}
