package project.meteo_sphere.model.services.region;


import java.util.List;

import project.meteo_sphere.model.entities.Region;
import project.meteo_sphere.repositories.region.RegionWithDepartmentsDTO;

/*
 * Service interface for Region entity.
 */
public interface IRegionService {
     /**
     * Finds a region by Id.
     *
     * @param id the region identifier
     * @return The Region
     */
    Region findByIdRegion(Integer id);

     /**
     * Finds a region by name.
     *
     * @param name the region name
     * @return The Region
     */
    Region findRegionByName(String name);


    /**
     * Gets the list of regions.
     *
     * @return The list of regions
     */
    List<Region> getAllRegion();

    /**
     * Gets the list of departements for a given region id.
     *
     * @param id the region id
     * @return a list of departements
     */
    RegionWithDepartmentsDTO getDepartementsByRegionId(Integer id);

    /**
     * Creates a new region.
     * @param region the region to create
     * @return The created Region
     * 
     * @throws IllegalArgumentException if the region name is null or empty
     */
    Region createRegion(Region region);


    /**
     * Deletes a region by id.
     * 
     * @param id the id of the region to delete
     * @return True if the region was deleted, false otherwise
     * 
     * @throws IllegalArgumentException if the region with the given id does not exist
     */
    Boolean deleteRegion(Integer id);
}
