package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
import learning.assignment_insurance.dto.building.BuildingCreateDTO;
import learning.assignment_insurance.dto.building.BuildingSearchDTO;
import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.dto.building.BuildingViewDTO;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.service.building.BuildingSearchServiceImpl;
import learning.assignment_insurance.service.building.BuildingServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@PreAuthorize("hasRole('BROKER')")
public class BuildingController {

    private final BuildingServiceImpl buildingServiceImpl;
    private final BuildingSearchServiceImpl buildingSearchServiceImpl;

    @Autowired
    public BuildingController(BuildingServiceImpl buildingServiceImpl, BuildingSearchServiceImpl buildingSearchServiceImpl) {
        this.buildingServiceImpl = buildingServiceImpl;
        this.buildingSearchServiceImpl = buildingSearchServiceImpl;
    }

    @PatchMapping("/updateBuilding")
    public ResponseEntity<Building> updateBuilding(@RequestParam("id") Long userId, @Valid @RequestBody BuildingUpdateDTO buildingUpdateDTO) {
        return ResponseEntity.ok(buildingServiceImpl.updateBuilding(userId, buildingUpdateDTO));
    }
    
    @GetMapping("/getBuildingById")
    public ResponseEntity<Object> getBuildingById(@RequestParam("id") Long id) {
        return ResponseEntity.ok(buildingServiceImpl.getBuildingById(id));
    }

    @PostMapping("/createBuilding")
    public ResponseEntity<Object> createBuilding(@RequestParam("clientId") Long clientId, @Valid @RequestBody BuildingCreateDTO buildingCreateDTO) {
        return ResponseEntity.ok(buildingServiceImpl.createBuilding(clientId, buildingCreateDTO));
    }

    @DeleteMapping("/deleteBuilding")
    public ResponseEntity<Object> deleteBuilding(@RequestParam("id") Long id) {
        return ResponseEntity.ok(buildingServiceImpl.deleteBuilding(id));
    }

    @PostMapping("/searchBuilding")
    public Page<BuildingViewDTO> searchBuilding(@Valid @RequestBody(required = false) BuildingSearchDTO dto,
                                        @RequestParam(defaultValue = "0") Integer page,
                                        @RequestParam(defaultValue = "20") Integer size,
                                        @RequestParam(defaultValue = "[]") String sort) {
        return buildingSearchServiceImpl.search(dto, page, size, sort);
    }
}
