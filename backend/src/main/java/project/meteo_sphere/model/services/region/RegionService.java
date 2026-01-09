package project.meteo_sphere.model.services.region;

import java.util.List;
import org.springframework.stereotype.Service;
import project.meteo_sphere.model.entities.Region;
import project.meteo_sphere.repositories.region.RegionRepository;
import project.meteo_sphere.repositories.region.RegionWithDepartmentsDTO;

/**
 * Service for Region entity.
 */
@Service
public class RegionService implements IRegionService {
    private final RegionRepository regionRepository;
    
    /**
     * Constructor for RegionService.
     * 
     * @param regionRepository the repository handling region operations in the database
     */
    public RegionService(RegionRepository regionRepository) {
        this.regionRepository = regionRepository;
    }
    
    @Override
    public Region findByIdRegion(Integer id) {
        return regionRepository.findById(id).orElse(null);
    }
    
    @Override
    public Region findRegionByName(String name) {
        return regionRepository.findByNom(name).orElse(null);
    }
    
    @Override
    public RegionWithDepartmentsDTO getDepartementsByRegionId(Integer id) {
        return regionRepository.findByIdWithDepartements(id)
            .map(region -> new RegionWithDepartmentsDTO(
                region.getIdRegion(),
                region.getNom(),
                region.getDepartements()))
            .orElse(null);
    }
    
    @Override
    public List<Region> getAllRegion() {
        return regionRepository.findAll();
    }
    
    @Override
    public Region createRegion(Region region) {
        if(region.getNom() == null || region.getNom().isEmpty()) {
            throw new IllegalArgumentException("Region name cannot be null or empty");
        }
        return regionRepository.save(region);
    }
    
    @Override
    public Boolean deleteRegion(Integer id) {
        if(regionRepository.existsById(id)) {
            regionRepository.deleteById(id);
            return true;
        } else {
           throw new IllegalArgumentException("Region with id " + id + " does not exist");
        }
    }
}