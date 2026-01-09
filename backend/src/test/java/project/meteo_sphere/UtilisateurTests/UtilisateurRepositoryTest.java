package project.meteo_sphere.UtilisateurTests;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import project.meteo_sphere.model.entities.Utilisateur;
import project.meteo_sphere.repositories.UtilisateurRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
public class UtilisateurRepositoryTest {
    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Test
    void testFindByMail() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom("John");
        utilisateur.setNom("Doe");
        utilisateur.setMail("john.doe@mail.test");
        utilisateur.setMotDePasse("trustN01");
        utilisateur.setRoleUtilisateur("ADMIN");
        entityManager.persistAndFlush(utilisateur);

        Optional<Utilisateur> found = utilisateurRepository.findByMail(utilisateur.getMail());
        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals(utilisateur.getIdUtilisateur(), found.get().getIdUtilisateur());
        Assertions.assertEquals("John", found.get().getPrenom());
        Assertions.assertEquals("Doe", found.get().getNom());
        Assertions.assertEquals("ADMIN", found.get().getRoleUtilisateur());

        Optional<Utilisateur> not_found = utilisateurRepository.findByMail("jane.doe@mail.test");
        Assertions.assertFalse(not_found.isPresent());
    }

    @Test
    void testFindById() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom("John");
        utilisateur.setNom("Doe");
        utilisateur.setMail("john.doe@mail.test");
        utilisateur.setMotDePasse("trustN01");
        utilisateur.setRoleUtilisateur("ADMIN");
        entityManager.persistAndFlush(utilisateur);

        Optional<Utilisateur> found = utilisateurRepository.findById(utilisateur.getIdUtilisateur());
        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals("John", found.get().getPrenom());
        Assertions.assertEquals("Doe", found.get().getNom());
        Assertions.assertEquals("john.doe@mail.test", found.get().getMail());
        Assertions.assertEquals("ADMIN", found.get().getRoleUtilisateur());

        Optional<Utilisateur> not_found = utilisateurRepository.findById(999);
        Assertions.assertFalse(not_found.isPresent());
    }

    @Test
    void testExistsByMail() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom("John");
        utilisateur.setNom("Doe");
        utilisateur.setMail("john.doe@mail.test");
        utilisateur.setMotDePasse("trustN01");
        utilisateur.setRoleUtilisateur("ADMIN");
        entityManager.persistAndFlush(utilisateur);

        Assertions.assertTrue(utilisateurRepository.existsByMail(utilisateur.getMail()));
        Assertions.assertFalse(utilisateurRepository.existsByMail("jane.doe@mail.test"));
    }

    @Test
    void testFindAll() {
        Utilisateur utilisateur1 = new Utilisateur();
        utilisateur1.setPrenom("John");
        utilisateur1.setNom("Doe");
        utilisateur1.setMail("john.doe@mail.test");
        utilisateur1.setMotDePasse("trustN01");
        utilisateur1.setRoleUtilisateur("USER");
        entityManager.persistAndFlush(utilisateur1);

        Utilisateur utilisateur2 = new Utilisateur();
        utilisateur2.setPrenom("Jane");
        utilisateur2.setNom("Doe");
        utilisateur2.setMail("jane.doe@mail.test");
        utilisateur2.setMotDePasse("trustN01");
        utilisateur2.setRoleUtilisateur("ADMIN");
        entityManager.persistAndFlush(utilisateur2);

        List<Utilisateur> utilisateurs = utilisateurRepository.findAll();
        Assertions.assertEquals(2, utilisateurs.size());
        Assertions.assertTrue(utilisateurs.stream().anyMatch(u -> u.getMail().equals("john.doe@mail.test")));
        Assertions.assertTrue(utilisateurs.stream().anyMatch(u -> u.getMail().equals("jane.doe@mail.test")));
    }
}
