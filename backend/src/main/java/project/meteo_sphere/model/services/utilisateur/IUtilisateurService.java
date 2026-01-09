package project.meteo_sphere.model.services.utilisateur;

import java.util.List;

import project.meteo_sphere.model.entities.Utilisateur;

/*
 * Service interface for Utilisateur entity
 */
public interface IUtilisateurService {

    /**
     * Adds a new user to the system
     * Implementations should handle email uniqueness checks and password encoding
     *
     * @param utilisateur The user entity to create
     * @return Saved user entity
     * @throws IllegalArgumentException if the email is already in use
     */
    public Utilisateur addUtilisateur(Utilisateur utilisateur);

    /**
     * Retrieves the list of all registered user
     *
     * @return A list of all utilisateurs
     */
    public List<Utilisateur> getAllUtilisateurs();

    /**
     * Retrieves a specific user by their unique identifier
     *
     * @param id The ID of the user to retrieve
     * @return The found user entity
     * @throws IllegalArgumentException if no user is found with the given id
     */
    public Utilisateur getUtilisateurById(Integer id);

    /**
     * Retrieves a specific user by their email address
     *
     * @param mail The email address of the user to retrieve
     * @return The found user entity
     * @throws IllegalArgumentException if no user is found with the given email
     */
    public Utilisateur getUtilisateurByMail(String mail);

    /**
     * Updates the information of an existing user
     *
     * @param id The Id of the user to update
     * @param utilisateur The entity containing the new data
     * @return The updated user entity
     * @throws IllegalArgumentException if the user does not exist
     */
    public Utilisateur updateUtilisateur(Integer id, Utilisateur utilisateur);

    /**
     * Deletes a user from the system based on their unique identifier
     *
     * @param id The Id of the user to delete
     * @throws IllegalArgumentException if the user does not exist
     */
    void deleteUtilisateur(Integer id);
} 
