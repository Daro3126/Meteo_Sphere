package project.meteo_sphere.model.services.departement;

import java.util.List;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import project.meteo_sphere.model.entities.Departement;
import project.meteo_sphere.repositories.DepartementRepository;

/**
 * Service for Departement Entity
 */
@Service
public class DepartementService implements IDepartementService {

    private final DepartementRepository departementRepository;
    
    /**
     * Constructor for the DepartementService class
     * 
     * @param departementRepository The repository handling database operations
     */
    public DepartementService(DepartementRepository departementRepository)
    {
        this.departementRepository = departementRepository;
    }

    @Async
    @Override
    public Departement findByIdDepartment(Integer id) {
        Departement departement = departementRepository.findById(id).orElse(null);
        return departement;
    }

    @Override
    public List<Departement> getAllDepartements() {
        List<Departement> departementList = this.departementRepository.findAll();
        return departementList;
    } 
    
}
