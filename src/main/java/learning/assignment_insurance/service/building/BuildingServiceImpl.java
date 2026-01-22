package learning.assignment_insurance.service.building;

import learning.assignment_insurance.dto.building.BuildingDTO;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.repository.BuildingRepository;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BuildingServiceImpl implements BuildingService {

    private final BuildingRepository buildingRepository;
    
    @Autowired
    public BuildingServiceImpl(BuildingRepository buildingRepository) {
        this.buildingRepository = buildingRepository;
    }

    public Building getBuildingById(Long id) {
        throw new NotImplementedException();
    }

    public Building updateBuilding(Long id, BuildingDTO buildingDTO) {
        throw new NotImplementedException();
    }

    public Building createBuilding(Long clientId, BuildingDTO buildingDTO) {
        throw new NotImplementedException();
    }

    public boolean deleteBuilding(Long id) {
        throw new NotImplementedException();
    }
}
