
package project.meteo_sphere.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import project.meteo_sphere.model.entities.Utilisateur;
import project.meteo_sphere.model.services.utilisateur.IUtilisateurService;

import java.util.List;

/**
 * REST Controller containing CRUD endpoints for an Utilisateur entity
 */
@RestController
@RequestMapping("/utilisateurs")
public class UtilisateurController {

    @Autowired
    private IUtilisateurService utilisateurService;

    /**
     * Creates a new user
     * @param utilisateur The user to create
     * @return The created user
     */
    @Operation(summary = "créer un nouvel utilisateur")
    @PostMapping
    public Utilisateur add(@RequestBody Utilisateur utilisateur) {
        return utilisateurService.addUtilisateur(utilisateur);
    }

    /**
     * Get an user by its id
     * @param id Id of the user to get
     * @return User if found
     */
    @Operation(summary = "recupérer un utilisateur par son id")
    @GetMapping("/{id}")
    public Utilisateur getById(@PathVariable Integer id) {
        return utilisateurService.getUtilisateurById(id);
    }

    /**
     * Get an user by its mail
     * @param mail Mail of the user
     * @return User if found
     */
    @Operation(summary = "recupérer un utilisateur par son mail")
    @GetMapping("/mail/{mail}")
    public Utilisateur getByMail(@PathVariable String mail) {
        return utilisateurService.getUtilisateurByMail(mail);
    }

    /**
     * Get all users
     * @return All users in the database
     */
    @Operation(summary = "recupérer tous les utilisateurs")
    @GetMapping
    public List<Utilisateur> getAll() {
        return utilisateurService.getAllUtilisateurs();
    }

    /**
     * Update an user
     * @param id Id of the user to update
     * @param utilisateur New object containging updated info of the user
     * @return The updated user
     */
    @Operation(summary = "Modifier les informations d'un utilisateur")
    @PutMapping("/{id}")
    public Utilisateur update(@PathVariable Integer id, @RequestBody Utilisateur utilisateur) {
        return utilisateurService.updateUtilisateur(id, utilisateur);
    }

    /**
     * Deletes an user
     * @param id Id of the user to delete
     * @return Success or failure
     */
    @Operation(summary = "Supprimer un utilisateur")
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Integer id) {
        utilisateurService.deleteUtilisateur(id);
        return "Utilisateur supprimé avec succès (ID : " + id + ")";
    }

    /**
     * Get the current user
     * @param authentication Auth info
     * @return Connected user, if any
     */
    @Operation(summary = "Recuperer l'utilisateur connecté")
    @GetMapping("/me")
    public Utilisateur getMe(Authentication authentication) {
        String mail = authentication.getName();
        return utilisateurService.getUtilisateurByMail(mail);
    }

    /**
     * Edit the authenticated user
     * @param utilisateur New object containging updated info of the user
     * @param authentication Auth info
     * @return The updated user, if any
     */
    @Operation(summary = "Modifier l'utilisateur connecté")
    @PutMapping("/me")
    public Utilisateur updateMe(@RequestBody Utilisateur utilisateur, Authentication authentication) {
        String mail = authentication.getName(); 
        Utilisateur existing = utilisateurService.getUtilisateurByMail(mail);
        return utilisateurService.updateUtilisateur(existing.getIdUtilisateur(), utilisateur);
    }

}
