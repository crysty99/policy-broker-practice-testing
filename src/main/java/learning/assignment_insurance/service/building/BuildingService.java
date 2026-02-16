package learning.assignment_insurance.service.building;

//import learning.assignment_insurance.dto.building.BuildingCreateDTO;
//import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.generated.model.BuildingCreateDTO;
import learning.assignment_insurance.generated.model.BuildingUpdateDTO;
import learning.assignment_insurance.generated.model.BuildingViewDTO;
import learning.assignment_insurance.model.entity.Building;

public interface BuildingService {

    BuildingViewDTO getBuildingView(Long id);

    Building getBuilding(Long id);

    BuildingViewDTO updateBuilding(Long id, BuildingUpdateDTO buildingDTO);

    BuildingViewDTO createBuilding(Long clientId, BuildingCreateDTO buildingCreateDTO);

    Boolean deleteBuilding(Long id);

    BuildingViewDTO mapToView(Building building);
}
