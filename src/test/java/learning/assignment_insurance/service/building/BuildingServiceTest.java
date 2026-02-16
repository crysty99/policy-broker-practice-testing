package learning.assignment_insurance.service.building;

import jakarta.persistence.EntityNotFoundException;
//import learning.assignment_insurance.dto.building.BuildingCreateDTO;
//import learning.assignment_insurance.dto.building.BuildingUpdateDTO;
import learning.assignment_insurance.generated.model.BuildingCreateDTO;
import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.generated.model.BuildingUpdateDTO;
import learning.assignment_insurance.generated.model.BuildingViewDTO;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.geography.City;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.repository.BuildingRepository;
import learning.assignment_insurance.repository.CityRepository;
import learning.assignment_insurance.service.client.ClientServiceImpl;
//import learning.assignment_insurance.util.BuildingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import learning.assignment_insurance.util.BuildingTestData;
import learning.assignment_insurance.util.builders.BuildingUpdateDTOBuilder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class BuildingServiceTest {

    @Mock private BuildingRepository buildingRepository;
    @Mock private CityRepository cityRepository;
    @Mock private ClientServiceImpl clientService;

    @InjectMocks private BuildingServiceImpl buildingService;

    private Client client;
    private City city;
    private City newCity;
    private Building existing;

    @BeforeEach
    void setup() {
        client = BuildingTestData.client(10L, "Client 1");
        city = BuildingTestData.city(20L, "Cluj-Napoca");
        newCity = BuildingTestData.city(30L, "Oradea");
        existing = BuildingTestData.existingBuilding(1L, client, city);
    }

    @Test
    void getBuildingById_found_returnsBuilding() {
        when(buildingRepository.findById(1L)).thenReturn(Optional.of(existing));

        Building result = buildingService.getBuilding(1L);

        assertSame(existing, result);
        verify(buildingRepository).findById(1L);
    }

    @Test
    void getBuildingView_notFound_throws() {
        when(buildingRepository.findById(404L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> buildingService.getBuildingView(404L));

        assertTrue(ex.getMessage().contains("Building not found: 404"));
        verify(buildingRepository).findById(404L);
    }

    @Test
    void createBuilding_happyPath_setsOwnerCityAndSaves() {
        BuildingCreateDTO dto = BuildingTestData.validCreateDTO();
        dto.setCityId(20L);

        when(clientService.getClient(10L)).thenReturn(client);
        when(cityRepository.findById(20L)).thenReturn(Optional.of(city));
        when(buildingRepository.save(any(Building.class))).thenAnswer(inv -> inv.getArgument(0));

        BuildingViewDTO saved = buildingService.createBuilding(10L, dto);

//        ArgumentCaptor<Building> captor = ArgumentCaptor.forClass(Building.class);
//        verify(buildingRepository).save(captor.capture());
//        Building toSave = captor.getValue();

        assertEquals(client.getId(), saved.getOwnerId());
        assertEquals(client.getName(), saved.getOwnerName());
        assertEquals(city.getId(), saved.getCityId());
        assertEquals(city.getName(), saved.getCityName());
        assertEquals(BuildingType.OFFICE, saved.getBuildingType());
        assertEquals(new BigDecimal("250000.00"), saved.getInsuredValue());
    }

    @Test
    void createBuilding_cityNotFound_throws() {
        BuildingCreateDTO dto = BuildingTestData.validCreateDTO();
        dto.setCityId(999L);

        when(clientService.getClient(10L)).thenReturn(client);
        when(cityRepository.findById(999L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> buildingService.createBuilding(10L, dto));

        assertTrue(ex.getMessage().contains("City not found: 999"));
        verify(buildingRepository, never()).save(any());
    }

    @Test
    void updateBuilding_partialUpdate_updatesOnlyNonNullFields() {
        BuildingUpdateDTO dto = BuildingUpdateDTOBuilder.empty()
                .cityId(30L)
                .year(2020)
                .build();

        when(buildingRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(cityRepository.findById(30L)).thenReturn(Optional.of(newCity));
        when(buildingRepository.save(any(Building.class))).thenAnswer(inv -> inv.getArgument(0));

        BuildingViewDTO updated = buildingService.updateBuilding(1L, dto);

        assertEquals(newCity.getName(), updated.getCityName());
        assertEquals(newCity.getId(), updated.getCityId());
        assertEquals(2020, updated.getConstructionYear());
        assertEquals(BuildingType.RESIDENTIAL, updated.getBuildingType()); // unchanged

        verify(cityRepository).findById(30L);
        verify(buildingRepository).save(existing);
    }

    @Test
    void updateBuilding_whenDtoEmpty_doesNotChangeAnything_andDoesNotQueryCityRepo() {
        BuildingUpdateDTO dto = BuildingTestData.emptyUpdateDTO();

        when(buildingRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(buildingRepository.save(any(Building.class))).thenAnswer(inv -> inv.getArgument(0));

        BuildingViewDTO updated = buildingService.updateBuilding(1L, dto);

        assertEquals(city.getId(), updated.getCityId());
        assertEquals(BuildingType.RESIDENTIAL, updated.getBuildingType());
        assertEquals(new BigDecimal("100000.00"), updated.getInsuredValue());

        verify(cityRepository, never()).findById(anyLong());
        verify(buildingRepository).save(existing);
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