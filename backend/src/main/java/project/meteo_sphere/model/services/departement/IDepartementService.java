package project.meteo_sphere.model.services.departement;

import java.util.List;

import project.meteo_sphere.model.entities.Departement;

/**
 * Service interface for Department entity
 */
public interface IDepartementService {

    /**
     * Finds a Department by ID
     * 
     * @param id The Department identifier
     * 
     * @returns The Department if found
     */
    Departement findByIdDepartment(Integer id);

    /**
     * Returns all Departements
     * 
     * @return A list containing all the Departements
     */
    List<Departement> getAllDepartements();
}
