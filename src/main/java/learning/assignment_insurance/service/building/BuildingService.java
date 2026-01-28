package learning.assignment_insurance.service.building;

import learning.assignment_insurance.dto.building.BuildingCreateDTO;
import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.model.entity.Building;

public interface BuildingService {

    Building getBuildingById(Long id);

    Building updateBuilding(Long id, BuildingUpdateDTO buildingDTO);

    Building createBuilding(Long clientId, BuildingCreateDTO buildingCreateDTO);

    boolean deleteBuilding(Long id);
}
