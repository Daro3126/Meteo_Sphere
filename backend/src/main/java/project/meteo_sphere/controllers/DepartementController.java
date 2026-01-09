package project.meteo_sphere.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import project.meteo_sphere.model.entities.Departement;
import project.meteo_sphere.model.services.departement.IDepartementService;

/**
 * REST controller for managing Departement entities.
 * All routes are prefixed with /departement.
 */
@RestController
@RequestMapping("/departement")
public class DepartementController {

    private final IDepartementService departementService;

    /**
     * Constructor of the DepartmentController class
     * 
     * @param departementService The service handling Departement related operations
     */
    public DepartementController(IDepartementService departementService) {
        this.departementService = departementService;
    }

    /**
     * Gets a departement by its id
     * 
     * @param id The id of the region
     * 
     * @return A response containing a departement if found, or a 404 response if
     *         not
     */
    @Operation(summary = "Gets a departement by its id")
    @GetMapping("/{id}")
    public ResponseEntity<Departement> findByIdDepartement(@PathVariable Integer id) {

        Departement departement = this.departementService.findByIdDepartment(id);

        if (departement != null) {
            return ResponseEntity.ok(departement);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Gets all departements 
     * 
     * @return A response containing a list of departements if found, or a 404 response if not
     */
    @GetMapping
    @Operation(summary = "Gets all departements")
    public ResponseEntity<List<Departement>> getAllDepartements() {
        List<Departement> departementList = this.departementService.getAllDepartements();
        if (departementList != null && !departementList.isEmpty()) {
            return ResponseEntity.ok(departementList);
        } else { 
            return ResponseEntity.notFound().build();
        } 
    }

}
