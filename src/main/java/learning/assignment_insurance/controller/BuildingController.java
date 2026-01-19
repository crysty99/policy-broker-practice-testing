package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
import learning.assignment_insurance.dto.BuildingDTO;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.service.building.BuildingServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@PreAuthorize("hasRole('BROKER')")
public class BuildingController {

    private final BuildingServiceImpl buildingServiceImpl;

    @Autowired
    public BuildingController(BuildingServiceImpl buildingServiceImpl) {
        this.buildingServiceImpl = buildingServiceImpl;
    }

    @PutMapping("/updateBuilding")
    public ResponseEntity<Building> updateBuilding(@RequestParam("id") Long userId, @Valid @RequestBody BuildingDTO buildingDTO) {
        return ResponseEntity.ok(buildingServiceImpl.updateBuilding(userId, buildingDTO));
    }
    
    @GetMapping("/getBuildingById")
    public ResponseEntity<Object> getBuildingById(@RequestParam("id") Long id) {
        return ResponseEntity.ok(buildingServiceImpl.getBuildingById(id));
    }

    @PostMapping("/createBuilding")
    public ResponseEntity<Object> createBuilding(@RequestParam("clientId") Long clientId, @Valid @RequestBody BuildingDTO buildingDTO) {
        return ResponseEntity.ok(buildingServiceImpl.createBuilding(clientId, buildingDTO));
    }

    @DeleteMapping("/deleteBuilding")
    public ResponseEntity<Object> deleteBuilding(@RequestParam("id") Long id) {
        return ResponseEntity.ok(buildingServiceImpl.deleteBuilding(id));
    }
}
