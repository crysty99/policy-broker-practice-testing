package learning.assignment_insurance.service.building;

import learning.assignment_insurance.dto.building.BuildingDTO;
import learning.assignment_insurance.model.entity.Building;

public interface BuildingService {

    Building getBuildingById(Long id);
    Building updateBuilding(Long id, BuildingDTO buildingDTO);
    Building createBuilding(Long clientId, BuildingDTO buildingDTO);
    boolean deleteBuilding(Long id);
}
