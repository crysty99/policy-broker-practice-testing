package learning.assignment_insurance.service.building;

import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.building.BuildingDTO;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.City;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.repository.BuildingRepository;
import learning.assignment_insurance.repository.CityRepository;
import learning.assignment_insurance.repository.ClientRepository;
import learning.assignment_insurance.service.client.ClientServiceImpl;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BuildingServiceImpl implements BuildingService {

    private final BuildingRepository buildingRepository;
    private final ClientServiceImpl clientService;
    private final CityRepository cityRepository;
    
    @Autowired
    public BuildingServiceImpl(BuildingRepository buildingRepository, ClientServiceImpl clientService, CityRepository cityRepository) {
        this.buildingRepository = buildingRepository;
        this.clientService = clientService;
        this.cityRepository = cityRepository;
    }

    public Building getBuildingById(Long id) {
        return buildingRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Building not found: " + id));
    }

    @Transactional
    public Building updateBuilding(Long id, BuildingDTO buildingDTO) {
        Building building = getBuildingById(id);
        if (buildingDTO.getCityId() != null) building.setCity(cityRepository.findById(buildingDTO.getCityId()).orElseThrow(() -> new EntityNotFoundException("City not found: " + buildingDTO.getCityId())));
        if (buildingDTO.getAddress() != null) building.setAddress(buildingDTO.getAddress());
        if (buildingDTO.getConstructionYear() != null) building.setConstructionYear(buildingDTO.getConstructionYear());
        if (buildingDTO.getBuildingType() != null) building.setBuildingType(buildingDTO.getBuildingType());
        if (buildingDTO.getNumberOfFloors() != null) building.setNumberOfFloors(buildingDTO.getNumberOfFloors());
        if (buildingDTO.getSurfaceArea() != null) building.setSurfaceArea(buildingDTO.getSurfaceArea());
        if (buildingDTO.getInsuredValue() != null) building.setInsuredValue(buildingDTO.getInsuredValue());
        if (buildingDTO.getRiskIndicators() != null) building.setRiskIndicators(buildingDTO.getRiskIndicators());
        return buildingRepository.save(building);
    }

    @Transactional
    public Building createBuilding(Long clientId, BuildingDTO buildingDTO) {
        Client owner = clientService.getClientById(clientId);
        City city = cityRepository.findById(buildingDTO.getCityId()).orElseThrow(() -> new EntityNotFoundException("City not found: " + buildingDTO.getCityId()));
        Building building = new Building();
        building.setOwner(owner);
        building.setCity(city);
        building.setAddress(buildingDTO.getAddress());
        building.setConstructionYear(buildingDTO.getConstructionYear());
        building.setBuildingType(buildingDTO.getBuildingType());
        building.setNumberOfFloors(buildingDTO.getNumberOfFloors());
        building.setSurfaceArea(buildingDTO.getSurfaceArea());
        building.setInsuredValue(buildingDTO.getInsuredValue());
        building.setRiskIndicators(buildingDTO.getRiskIndicators());
        return buildingRepository.save(building);
    }

    public boolean deleteBuilding(Long id) {
        if (buildingRepository.existsById(id)) {
            buildingRepository.deleteById(id);
            return true;
        } else throw new EntityNotFoundException("Building not found: " + id);
    }
}
