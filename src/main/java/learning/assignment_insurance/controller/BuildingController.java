package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
//import learning.assignment_insurance.dto.building.BuildingCreateDTO;
//import learning.assignment_insurance.dto.building.BuildingSearchDTO;
//import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
//import learning.assignment_insurance.dto.building.BuildingViewDTO;
import learning.assignment_insurance.generated.api.BuildingManagementApi;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.service.building.BuildingSearchServiceImpl;
import learning.assignment_insurance.service.building.BuildingServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@PreAuthorize("hasRole('BROKER')")
public class BuildingController implements BuildingManagementApi {

    private final BuildingServiceImpl buildingServiceImpl;
    private final BuildingSearchServiceImpl buildingSearchServiceImpl;

    @Autowired
    public BuildingController(BuildingServiceImpl buildingServiceImpl, BuildingSearchServiceImpl buildingSearchServiceImpl) {
        this.buildingServiceImpl = buildingServiceImpl;
        this.buildingSearchServiceImpl = buildingSearchServiceImpl;
    }

    @Override
    public ResponseEntity<BuildingViewDTO> updateBuilding(Long id, BuildingUpdateDTO buildingUpdateDTO) {
        return ResponseEntity.ok(buildingServiceImpl.updateBuilding(id, buildingUpdateDTO));
    }

    @Override
    public ResponseEntity<BuildingViewDTO> getBuildingById(Long id) {
        return ResponseEntity.ok(buildingServiceImpl.getBuildingView(id));
    }

    @Override
    public ResponseEntity<BuildingViewDTO> createBuilding(Long clientId, BuildingCreateDTO buildingCreateDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(buildingServiceImpl.createBuilding(clientId, buildingCreateDTO));
    }

    @Override
    public ResponseEntity<Boolean> deleteBuilding(Long id) {
        return ResponseEntity.ok(buildingServiceImpl.deleteBuilding(id));
    }

    @Override
    public ResponseEntity<BuildingViewDTOPage> searchBuilding(Integer page, Integer size, String sort, BuildingSearchDTO dto) {
        var result = buildingSearchServiceImpl.search(dto, page, size, sort);
        return ResponseEntity.ok(buildingSearchServiceImpl.toView(result));
    }
}
