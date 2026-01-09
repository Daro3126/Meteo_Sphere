package project.meteo_sphere.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import project.meteo_sphere.model.entities.Station;

@Repository
public interface StationRepository extends JpaRepository<Station, Integer> {

}
