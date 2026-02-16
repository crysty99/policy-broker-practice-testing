package learning.assignment_insurance.service.building;

import jakarta.persistence.EntityNotFoundException;
//import learning.assignment_insurance.dto.building.BuildingCreateDTO;
//import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.generated.model.BuildingCreateDTO;
import learning.assignment_insurance.generated.model.BuildingUpdateDTO;
import learning.assignment_insurance.generated.model.BuildingViewDTO;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.model.embeddable.RiskIndicators;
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

    @Override
    public BuildingViewDTO getBuildingView(Long id) {
        return mapToView(getBuilding(id));
    }

    @Override
    public Building getBuilding(Long id) {
        return buildingRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Building not found: " + id));
    }

    @Override
    @Transactional
    public BuildingViewDTO updateBuilding(Long id, BuildingUpdateDTO buildingUpdateDTO) {
        Building building = getBuilding(id);
        if (buildingUpdateDTO.getCityId().isPresent()) building.setCity(cityRepository.findById(buildingUpdateDTO.getCityId().get()).orElseThrow(() -> new EntityNotFoundException("City not found: " + buildingUpdateDTO.getCityId())));
        if (buildingUpdateDTO.getAddress() != null) building.setAddress(Address.toEmbeddable(buildingUpdateDTO.getAddress()));
        if (buildingUpdateDTO.getConstructionYear().isPresent()) building.setConstructionYear(buildingUpdateDTO.getConstructionYear().get());
        if (buildingUpdateDTO.getBuildingType() != null) building.setBuildingType(buildingUpdateDTO.getBuildingType());
        if (buildingUpdateDTO.getNumberOfFloors().isPresent()) building.setNumberOfFloors(buildingUpdateDTO.getNumberOfFloors().get());
        if (buildingUpdateDTO.getSurfaceArea().isPresent()) building.setSurfaceArea(buildingUpdateDTO.getSurfaceArea().get());
        if (buildingUpdateDTO.getInsuredValue().isPresent()) building.setInsuredValue(buildingUpdateDTO.getInsuredValue().get());
        if (buildingUpdateDTO.getRiskIndicators() != null) building.setRiskIndicators(RiskIndicators.toEmbeddable(buildingUpdateDTO.getRiskIndicators()));
        return mapToView(buildingRepository.save(building));
    }

    @Override
    @Transactional
    public BuildingViewDTO createBuilding(Long clientId, BuildingCreateDTO buildingCreateDTO) {
        Client owner = clientService.getClient(clientId);
        City city = cityRepository.findById(buildingCreateDTO.getCityId()).orElseThrow(() -> new EntityNotFoundException("City not found: " + buildingCreateDTO.getCityId()));
        Building building = new Building();
        building.setOwner(owner);
        building.setCity(city);
        building.setAddress(Address.toEmbeddable(buildingCreateDTO.getAddress()));
        building.setConstructionYear(buildingCreateDTO.getConstructionYear());
        building.setBuildingType(buildingCreateDTO.getBuildingType());
        building.setNumberOfFloors(buildingCreateDTO.getNumberOfFloors());
        building.setSurfaceArea(buildingCreateDTO.getSurfaceArea());
        building.setInsuredValue(buildingCreateDTO.getInsuredValue());
        building.setRiskIndicators(RiskIndicators.toEmbeddable(buildingCreateDTO.getRiskIndicators()));
        return mapToView(buildingRepository.save(building));
    }

    @Override
    public Boolean deleteBuilding(Long id) {
        if (buildingRepository.existsById(id)) {
            buildingRepository.deleteById(id);
            return true;
        } else throw new EntityNotFoundException("Building not found: " + id);
    }

    @Override
    public BuildingViewDTO mapToView(Building building) {
        if (building == null) return null;

        Address address = building.getAddress();
        City city = building.getCity();
        Client owner = building.getOwner();

        Long cityId = city != null ? city.getId() : null;
        String cityName = city != null ? city.getName() : null;

        Long countyId = (city != null && city.getCounty() != null) ? city.getCounty().getId() : null;
        String countyName = (city != null && city.getCounty() != null) ? city.getCounty().getName() : null;

        Long countryId = (city != null && city.getCounty() != null && city.getCounty().getCountry() != null)
                ? city.getCounty().getCountry().getId() : null;
        String countryName = (city != null && city.getCounty() != null && city.getCounty().getCountry() != null)
                ? city.getCounty().getCountry().getName() : null;

        Long ownerId = owner != null ? owner.getId() : null;
        String ownerName = owner != null ? owner.getName() : null;

        return new BuildingViewDTO()
                .id(building.getId())
                .street(address != null ? address.getStreet() : null)
                .number(address != null ? address.getNumber() : null)
                .zipCode(address != null ? address.getZipCode() : null)
                .constructionYear(building.getConstructionYear())
                .buildingType(building.getBuildingType())
                .numberOfFloors(building.getNumberOfFloors())
                .surfaceArea(building.getSurfaceArea())
                .insuredValue(building.getInsuredValue())
                .cityId(cityId)
                .cityName(cityName)
                .countyId(countyId)
                .countyName(countyName)
                .countryId(countryId)
                .countryName(countryName)
                .ownerId(ownerId)
                .ownerName(ownerName);
    }

}
