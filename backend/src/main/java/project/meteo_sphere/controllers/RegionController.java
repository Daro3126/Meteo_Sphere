package project.meteo_sphere.controllers;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import project.meteo_sphere.model.entities.Region;
import project.meteo_sphere.model.services.region.IRegionService;
import project.meteo_sphere.repositories.region.RegionWithDepartmentsDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


/**
 * REST controller for managing Region entities.
 * All routes are prefixed with /region.
 */
@RestController
@RequestMapping("/region")
public class RegionController {
    private final IRegionService regionService;

    /*
     * Constructor for RegionController.
     * 
     * @param regionService the service handling region operations
     */
    public RegionController(IRegionService regionService) {
        this.regionService = regionService;
    }

    /**
     * Gets a region by its id.
     *
     * @param id the id of the region
     * @return ResponseEntity containing the region if found, or 404 if not found
     */
        @Operation(summary = "Get region by id")
    @GetMapping("/{id}")
    public ResponseEntity<Region> findByIdRegion(@PathVariable Integer id) {
        Region region = this.regionService.findByIdRegion(id);
        
        if (region != null) {
            return ResponseEntity.ok(region);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

        @Operation(summary = "Get all regions")
    @GetMapping
    public ResponseEntity<List<Region>> getAllRegions() {
        List<Region> regionList = this.regionService.getAllRegion();
        
        if (regionList != null && !regionList.isEmpty()) {
            return ResponseEntity.ok(regionList);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Gets a region by its name.
     *
     * @param name the name of the region
     * @return ResponseEntity containing the region if found, or 404 if not found
     */
        @Operation(summary = "Get region by its name")
    @GetMapping("/name/{name}")
    public ResponseEntity<Region> findRegionByName(@PathVariable String name) {
        Region region = this.regionService.findRegionByName(name);
        
        if (region != null) {
            return ResponseEntity.ok(region);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Creates a new region.
     * 
     * @param region the region to create
     * @return ResponseEntity containing the created region
     * 
     * @throws IllegalArgumentException if the region name is null or empty
     */
        @Operation(summary = "Creates a new region.")
    @PostMapping
    public ResponseEntity<?> createRegion(@RequestBody Region region) {
        try {
            Region createdRegion = this.regionService.createRegion(region);
            return ResponseEntity.ok(createdRegion);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    

    /**
     * Gets the departements of a region by its id.
     * @param id the id of the region
     * @return ResponseEntity containing the RegionWithDepartmentsDTO if found, or 404 if not found
     */
        @Operation(summary = "Gets the departements of a region by its id.")
    @GetMapping("/departements/{id}")
    public ResponseEntity<RegionWithDepartmentsDTO> getDepartementsByRegion(@PathVariable Integer id) {
        RegionWithDepartmentsDTO regionDTO = this.regionService.getDepartementsByRegionId(id);
        
        if (regionDTO != null) {
            return ResponseEntity.ok(regionDTO);
        } else {
            return ResponseEntity.notFound().build();
        }
    }


    /**
     * Deletes a region by its id.
     * 
     * @param id the id of the region to delete
     * @return ResponseEntity indicating the result of the deletion
     */
        @Operation(summary = "Deletes a region by its id.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRegion(@PathVariable Integer id) {
        try {
            this.regionService.deleteRegion(id);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}