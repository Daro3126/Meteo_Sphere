package project.meteo_sphere.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import project.meteo_sphere.model.entities.Departement;

/**
 * Repository interface for Departement entity
 */
public interface  DepartementRepository extends JpaRepository<Departement, Integer>{
    
}
