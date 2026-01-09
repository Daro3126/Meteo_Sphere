package project.meteo_sphere.repositories.region;

import java.util.List;

import project.meteo_sphere.model.entities.Departement;

/*
 * Data Transfer Object for Region with its Departments.
 */
public class RegionWithDepartmentsDTO {
    private Integer idRegion;
    private String nom;
    private List<Departement> departements;

    /*
     * Gets the id of the region.
     */
    public Integer getIdRegion() {
        return idRegion;
    }

    /* Gets the name of the region. */
    public String getNom() {
        return nom;
    }

    /**
     * Gets the list of departements in the region.
     * @return the list of departements
     */
    public List<Departement> getDepartements() {
        return departements;
    }

    /**
     * Constructor for RegionWithDepartmentsDTO.
     * @param idRegion the id of the region
     * @param nom the name of the region
     * @param departements the list of departements in the region
     */
    public RegionWithDepartmentsDTO(Integer idRegion, String nom, List<Departement> departements) {
        this.idRegion = idRegion;
        this.nom = nom;
        this.departements = departements;
    }
}
