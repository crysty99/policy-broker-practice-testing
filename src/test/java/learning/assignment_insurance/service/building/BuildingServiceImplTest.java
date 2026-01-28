package learning.assignment_insurance.service.building;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import learning.assignment_insurance.dto.building.BuildingCreateDTO;
import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.model.embeddable.RiskIndicators;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.City;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.repository.BuildingRepository;
import learning.assignment_insurance.repository.CityRepository;
import learning.assignment_insurance.service.client.ClientServiceImpl;
import learning.assignment_insurance.util.BuildingType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class BuildingServiceImplTest {

    @Mock
    private BuildingRepository buildingRepository;

    @Mock
    private CityRepository cityRepository;

    @Mock
    private ClientServiceImpl clientService;

    @InjectMocks
    private BuildingServiceImpl buildingService;

    private final Validator validator;

    BuildingServiceImplTest() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            this.validator = factory.getValidator();
        }
    }

    private Client client;
    private City city;
    private City newCity;
    private Building mockExistingBuilding;
    private Building mockUpdatedBuilding;
    private BuildingUpdateDTO buildingUpdateDTO;

    @BeforeEach
    void setup() {
        client = new Client();
        client.setId(10L);
        client.setName("Client 1");

        city = new City();
        city.setId(20L);
        city.setName("Cluj-Napoca");

        newCity = new City();
        newCity.setId(30L);
        newCity.setName("Oradea");

        mockExistingBuilding = new Building();
        mockExistingBuilding.setId(1L);
        mockExistingBuilding.setOwner(client);
        mockExistingBuilding.setCity(city);
        mockExistingBuilding.setAddress(new Address("street", "number", "zipcode"));
        mockExistingBuilding.setConstructionYear(2000);
        mockExistingBuilding.setBuildingType(BuildingType.RESIDENTIAL);
        mockExistingBuilding.setSurfaceArea(120.0);
        mockExistingBuilding.setNumberOfFloors(3);
        mockExistingBuilding.setInsuredValue(new BigDecimal("100000.00"));
        mockExistingBuilding.setRiskIndicators(new RiskIndicators(false, true));

        buildingUpdateDTO = new BuildingUpdateDTO();
        buildingUpdateDTO.setCityId(30L);
        buildingUpdateDTO.setAddress(new Address("street2", "number2", "zipcode2"));
        buildingUpdateDTO.setConstructionYear(2020);
        buildingUpdateDTO.setBuildingType(BuildingType.OFFICE);
        buildingUpdateDTO.setSurfaceArea(300.0);
        buildingUpdateDTO.setNumberOfFloors(4);
        buildingUpdateDTO.setInsuredValue(new BigDecimal("250000.00"));
        buildingUpdateDTO.setRiskIndicators(new RiskIndicators(true, false));

        mockUpdatedBuilding = new Building();
        mockUpdatedBuilding.setId(1L);
        mockUpdatedBuilding.setOwner(client);
        mockUpdatedBuilding.setCity(newCity);
        mockUpdatedBuilding.setAddress(new Address("street2", "number2", "zipcode2"));
        mockUpdatedBuilding.setConstructionYear(2020);
        mockUpdatedBuilding.setBuildingType(BuildingType.OFFICE);
        mockUpdatedBuilding.setSurfaceArea(300.0);
        mockUpdatedBuilding.setNumberOfFloors(4);
        mockUpdatedBuilding.setInsuredValue(new BigDecimal("250000.00"));
        mockUpdatedBuilding.setRiskIndicators(new RiskIndicators(true, false));
    }

    @AfterEach
    void teardown() {
    }

    @Test
    void getBuildingById_found_returnsBuilding() {
        when(buildingRepository.findById(1L)).thenReturn(Optional.of(mockExistingBuilding));

        Building result = buildingService.getBuildingById(1L);

        assertSame(mockExistingBuilding, result);
        verify(buildingRepository).findById(1L);
    }

    @Test
    void getBuildingById_notFound_throws() {
        when(buildingRepository.findById(404L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> buildingService.getBuildingById(404L));

        assertTrue(ex.getMessage().contains("Building not found: 404"));
        verify(buildingRepository).findById(404L);
    }

    @Test
    void createBuilding_happyPath_setsFieldsAndSaves() {
        BuildingCreateDTO dto = new BuildingCreateDTO();
        dto.setCityId(20L);
        dto.setConstructionYear(2010);
        dto.setBuildingType(BuildingType.OFFICE);
        dto.setNumberOfFloors(5);
        dto.setSurfaceArea(300.0);
        dto.setInsuredValue(new BigDecimal("250000.00"));
        dto.setRiskIndicators(new RiskIndicators(false, true));
        dto.setAddress(new Address("street", "number", "zipcode"));

        when(clientService.getClientById(10L)).thenReturn(client);
        when(cityRepository.findById(20L)).thenReturn(Optional.of(city));

        ArgumentCaptor<Building> captor = ArgumentCaptor.forClass(Building.class);
        when(buildingRepository.save(any(Building.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Building saved = buildingService.createBuilding(10L, dto);

        verify(buildingRepository).save(captor.capture());
        Building toSave = captor.getValue();

        assertSame(client, toSave.getOwner());
        assertSame(city, toSave.getCity());
        assertEquals(2010, toSave.getConstructionYear());
        assertEquals(BuildingType.OFFICE, toSave.getBuildingType());
        assertEquals(5, toSave.getNumberOfFloors());
        assertEquals(300.0, toSave.getSurfaceArea());
        assertEquals(new BigDecimal("250000.00"), toSave.getInsuredValue());
        assertNotNull(toSave.getAddress());
        assertEquals("street", toSave.getAddress().getStreet());
        assertEquals("number", toSave.getAddress().getNumber());
        assertEquals("zipcode", toSave.getAddress().getZipCode());
        assertNotNull(toSave.getRiskIndicators());
        assertTrue(toSave.getRiskIndicators().isEarthquakeZone());
        assertFalse(toSave.getRiskIndicators().isFloodZone());

        assertSame(toSave, saved);
    }

    @Test
    void createBuilding_cityNotFound_throws() {
        BuildingCreateDTO dto = new BuildingCreateDTO();
        dto.setCityId(999L);

        when(clientService.getClientById(10L)).thenReturn(client);
        when(cityRepository.findById(999L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> buildingService.createBuilding(10L, dto));

        assertTrue(ex.getMessage().contains("City not found: 999"));
        verify(buildingRepository, never()).save(any());
    }

    @Test
    void createBuilding_negativeInsuredValue_throws() {
        BuildingCreateDTO dto = new BuildingCreateDTO();
        dto.setInsuredValue(new BigDecimal("-1.00"));

        Set<ConstraintViolation<BuildingCreateDTO>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals("insuredValue") &&
                        v.getMessage().contains("negative")));

        verify(buildingRepository, never()).save(any());
    }

    @Test
    void updateBuilding_partialUpdate_updatesOnlyNonNullFields() {
        BuildingUpdateDTO dto = new BuildingUpdateDTO();
        dto.setCityId(30L);
        dto.setConstructionYear(2020);
        // no buildingType set - keep old value

        when(buildingRepository.findById(1L)).thenReturn(Optional.of(mockExistingBuilding));
        when(cityRepository.findById(30L)).thenReturn(Optional.of(newCity));
        when(buildingRepository.save(any(Building.class))).thenAnswer(inv -> inv.getArgument(0));

        Building updated = buildingService.updateBuilding(1L, dto);

        assertSame(newCity, updated.getCity());
        assertEquals(2020, updated.getConstructionYear());
        assertEquals(BuildingType.RESIDENTIAL, updated.getBuildingType()); // unchanged

        verify(buildingRepository).save(mockExistingBuilding);
    }

    @Test
    void updateBuilding_fullUpdate_trueHits() {
        when(buildingRepository.findById(1L)).thenReturn(Optional.of(mockExistingBuilding));
        when(cityRepository.findById(30L)).thenReturn(Optional.of(newCity));
        when(buildingRepository.save(any(Building.class))).thenAnswer(inv -> inv.getArgument(0));

        Building updated = buildingService.updateBuilding(1L, buildingUpdateDTO);

        assertEquals(updated, mockUpdatedBuilding);

        verify(buildingRepository).save(mockExistingBuilding);
    }

    @Test
    void updateBuilding_nullFields_falseHits() {
        BuildingUpdateDTO emptyDTO = new BuildingUpdateDTO();

        when(buildingRepository.findById(1L)).thenReturn(Optional.of(mockExistingBuilding));
        when(buildingRepository.save(any(Building.class))).thenAnswer(inv -> inv.getArgument(0));

        Building updated = buildingService.updateBuilding(1L, emptyDTO);

//        assertEquals(updated, mockExistingBuilding);
        assertSame(client, updated.getOwner());
        assertSame(city, updated.getCity());
        assertEquals(2000, updated.getConstructionYear());
        assertEquals(BuildingType.RESIDENTIAL, updated.getBuildingType());
        assertEquals(3, updated.getNumberOfFloors());
        assertEquals(120, updated.getSurfaceArea());
        assertEquals(new BigDecimal("100000.00"), updated.getInsuredValue());
        assertNotNull(updated.getAddress());
        assertEquals("street", updated.getAddress().getStreet());
        assertEquals("number", updated.getAddress().getNumber());
        assertEquals("zipcode", updated.getAddress().getZipCode());
        assertNotNull(updated.getRiskIndicators());
        assertTrue(updated.getRiskIndicators().isEarthquakeZone());
        assertFalse(updated.getRiskIndicators().isFloodZone());

        verify(buildingRepository).save(mockExistingBuilding);
    }

    @Test
    void deleteBuilding_exists_deletesAndReturnsTrue() {
        when(buildingRepository.existsById(1L)).thenReturn(true);

        boolean result = buildingService.deleteBuilding(1L);

        assertTrue(result);
        verify(buildingRepository).deleteById(1L);
    }

    @Test
    void deleteBuilding_notFound_throws() {
        when(buildingRepository.existsById(404L)).thenReturn(false);

        assertThrows(EntityNotFoundException.class,
                () -> buildingService.deleteBuilding(404L));

        verify(buildingRepository, never()).deleteById(anyLong());
    }

}