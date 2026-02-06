package learning.assignment_insurance.service.building;

import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.building.BuildingCreateDTO;
import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.geography.City;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.repository.BuildingRepository;
import learning.assignment_insurance.repository.CityRepository;
import learning.assignment_insurance.service.client.ClientService;
import learning.assignment_insurance.service.client.ClientServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BuildingServiceImpl implements BuildingService {

    private final BuildingRepository buildingRepository;
    private final ClientService clientService;
    private final CityRepository cityRepository;

    @Autowired
    public BuildingServiceImpl(BuildingRepository buildingRepository, ClientServiceImpl clientService, CityRepository cityRepository) {
        this.buildingRepository = buildingRepository;
        this.cityRepository = cityRepository;
        this.clientService = clientService;
    }

    public Building getBuildingById(Long id) {
        return buildingRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Building not found: " + id));
    }

    @Transactional
    public Building updateBuilding(Long id, BuildingUpdateDTO buildingUpdateDTO) {
        Building building = getBuildingById(id);
        if (buildingUpdateDTO.getCityId() != null) building.setCity(cityRepository.findById(buildingUpdateDTO.getCityId()).orElseThrow(() -> new EntityNotFoundException("City not found: " + buildingUpdateDTO.getCityId())));
        if (buildingUpdateDTO.getAddress() != null) building.setAddress(buildingUpdateDTO.getAddress());
        if (buildingUpdateDTO.getConstructionYear() != null) building.setConstructionYear(buildingUpdateDTO.getConstructionYear());
        if (buildingUpdateDTO.getBuildingType() != null) building.setBuildingType(buildingUpdateDTO.getBuildingType());
        if (buildingUpdateDTO.getNumberOfFloors() != null) building.setNumberOfFloors(buildingUpdateDTO.getNumberOfFloors());
        if (buildingUpdateDTO.getSurfaceArea() != null) building.setSurfaceArea(buildingUpdateDTO.getSurfaceArea());
        if (buildingUpdateDTO.getInsuredValue() != null) building.setInsuredValue(buildingUpdateDTO.getInsuredValue());
        if (buildingUpdateDTO.getRiskIndicators() != null) building.setRiskIndicators(buildingUpdateDTO.getRiskIndicators());
        return buildingRepository.save(building);
    }

    @Transactional
    public Building createBuilding(Long clientId, BuildingCreateDTO buildingCreateDTO) {
        Client owner = clientService.getClientById(clientId);
        City city = cityRepository.findById(buildingCreateDTO.getCityId()).orElseThrow(() -> new EntityNotFoundException("City not found: " + buildingCreateDTO.getCityId()));
        Building building = new Building();
        building.setOwner(owner);
        building.setCity(city);
        building.setAddress(buildingCreateDTO.getAddress());
        building.setConstructionYear(buildingCreateDTO.getConstructionYear());
        building.setBuildingType(buildingCreateDTO.getBuildingType());
        building.setNumberOfFloors(buildingCreateDTO.getNumberOfFloors());
        building.setSurfaceArea(buildingCreateDTO.getSurfaceArea());
        building.setInsuredValue(buildingCreateDTO.getInsuredValue());
        building.setRiskIndicators(buildingCreateDTO.getRiskIndicators());
        return buildingRepository.save(building);
    }

    public boolean deleteBuilding(Long id) {
        if (buildingRepository.existsById(id)) {
            buildingRepository.deleteById(id);
            return true;
        } else throw new EntityNotFoundException("Building not found: " + id);
    }
}
