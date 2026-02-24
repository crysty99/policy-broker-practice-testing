package learning.assignment_insurance.service.metadata.riskFactor;

import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationCreateDTO;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationUpdateDTO;
import learning.assignment_insurance.dto.metadata.riskFactor.RiskFactorConfigurationViewDTO;
import learning.assignment_insurance.model.entity.metadata.RiskFactorConfiguration;
import learning.assignment_insurance.repository.RiskFactorConfigurationRepository;
import learning.assignment_insurance.generated.model.BuildingType;

import learning.assignment_insurance.util.RiskLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RiskFactorConfigurationServiceImplTest {

    @Mock
    private RiskFactorConfigurationRepository riskRepository;

    @InjectMocks
    private RiskFactorConfigurationServiceImpl riskService;

    private RiskFactorConfiguration byCity;
    private RiskFactorConfiguration byType;

    @BeforeEach
    void setup() {
        byCity = new RiskFactorConfiguration();
        byCity.setId(1L);
        byCity.setLevel(RiskLevel.CITY);
        byCity.setReferenceId(100L);
        byCity.setBuildingType(null);
        byCity.setAdjustmentPercentage(new BigDecimal("0.10"));
        byCity.setActive(true);

        byType = new RiskFactorConfiguration();
        byType.setId(2L);
        byType.setLevel(RiskLevel.BUILDING_TYPE);
        byType.setReferenceId(null);
        byType.setBuildingType(BuildingType.RESIDENTIAL);
        byType.setAdjustmentPercentage(new BigDecimal("0.05"));
        byType.setActive(false);
    }

    @Test
    void listAll_returnsMappedDTOs() {
        when(riskRepository.findAll()).thenReturn(List.of(byCity, byType));

        List<RiskFactorConfigurationViewDTO> result = riskService.listAll();

        assertEquals(2, result.size());

        RiskFactorConfigurationViewDTO r1 = result.get(0);
        assertEquals(1L, r1.getId());
        assertEquals(RiskLevel.CITY, r1.getLevel());
        assertEquals(100L, r1.getReferenceId());
        assertNull(r1.getBuildingType());
        assertEquals(new BigDecimal("0.10"), r1.getAdjustmentPercentage());
        assertTrue(r1.isActive());

        RiskFactorConfigurationViewDTO r2 = result.get(1);
        assertEquals(2L, r2.getId());
        assertEquals(RiskLevel.BUILDING_TYPE, r2.getLevel());
        assertNull(r2.getReferenceId());
        assertEquals(BuildingType.RESIDENTIAL, r2.getBuildingType());
        assertEquals(new BigDecimal("0.05"), r2.getAdjustmentPercentage());
        assertFalse(r2.isActive());

        verify(riskRepository).findAll();
    }

    @Test
    void getConfigurationView_found_returnsDTO() {
        when(riskRepository.findById(1L)).thenReturn(Optional.of(byCity));

        RiskFactorConfigurationViewDTO dto = riskService.getConfigurationView(1L);

        assertEquals(1L, dto.getId());
        assertEquals(RiskLevel.CITY, dto.getLevel());
        assertEquals(100L, dto.getReferenceId());
        assertEquals(new BigDecimal("0.10"), dto.getAdjustmentPercentage());
        assertTrue(dto.isActive());
    }

    @Test
    void getConfigurationView_notFound_throws() {
        when(riskRepository.findById(404L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> riskService.getConfigurationView(404L));

        assertTrue(ex.getMessage().contains("RiskFactorConfiguration not found: 404"));
    }

    @Test
    void create_CITY_missingReferenceId_throws() {
        RiskFactorConfigurationCreateDTO dto = new RiskFactorConfigurationCreateDTO();
        dto.setLevel(RiskLevel.CITY);
        dto.setReferenceId(null);
        dto.setBuildingType(null);
        dto.setAdjustmentPercentage(new BigDecimal("0.10"));
        dto.setActive(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> riskService.create(dto));
        assertTrue(ex.getMessage().contains("referenceId is required"));

        verify(riskRepository, never()).save(any());
    }

    @Test
    void create_BUILDING_TYPE_missingBuildingType_throws() {
        RiskFactorConfigurationCreateDTO dto = new RiskFactorConfigurationCreateDTO();
        dto.setLevel(RiskLevel.BUILDING_TYPE);
        dto.setReferenceId(null);
        dto.setBuildingType(null);
        dto.setAdjustmentPercentage(new BigDecimal("0.10"));
        dto.setActive(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> riskService.create(dto));
        assertTrue(ex.getMessage().contains("buildingType is required"));

        verify(riskRepository, never()).save(any());
    }

    @Test
    void create_happyPath_setsFieldsAndSaves_activeNull_defaultsToFalse() {
        RiskFactorConfigurationCreateDTO dto = new RiskFactorConfigurationCreateDTO();
        dto.setLevel(RiskLevel.CITY);
        dto.setReferenceId(777L);
        dto.setBuildingType(null);
        dto.setAdjustmentPercentage(new BigDecimal("0.15"));
        dto.setActive(null);

        when(riskRepository.save(any(RiskFactorConfiguration.class))).thenAnswer(inv -> {
            RiskFactorConfiguration saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        RiskFactorConfigurationViewDTO result = riskService.create(dto);

        ArgumentCaptor<RiskFactorConfiguration> captor = ArgumentCaptor.forClass(RiskFactorConfiguration.class);
        verify(riskRepository).save(captor.capture());
        RiskFactorConfiguration toSave = captor.getValue();

        assertEquals(RiskLevel.CITY, toSave.getLevel());
        assertEquals(777L, toSave.getReferenceId());
        assertNull(toSave.getBuildingType());
        assertEquals(new BigDecimal("0.15"), toSave.getAdjustmentPercentage());
        assertFalse(toSave.isActive());

        assertEquals(10L, result.getId());
        assertEquals(RiskLevel.CITY, result.getLevel());
        assertEquals(777L, result.getReferenceId());
        assertFalse(result.isActive());
    }

    @Test
    void update_notFound_throws() {
        when(riskRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> riskService.update(404L, new RiskFactorConfigurationUpdateDTO()));

        verify(riskRepository, never()).save(any());
    }

    @Test
    void update_keepsExistingCombination_whenLevelAndKeysNotProvided_updatesOnlyProvidedFields() {
        RiskFactorConfigurationUpdateDTO dto = new RiskFactorConfigurationUpdateDTO();
        dto.setAdjustmentPercentage(new BigDecimal("0.20"));
        dto.setActive(false);

        when(riskRepository.findById(1L)).thenReturn(Optional.of(byCity));
        when(riskRepository.save(any(RiskFactorConfiguration.class))).thenAnswer(inv -> inv.getArgument(0));

        RiskFactorConfigurationViewDTO result = riskService.update(1L, dto);

        assertEquals(RiskLevel.CITY, byCity.getLevel());
        assertEquals(100L, byCity.getReferenceId());
        assertNull(byCity.getBuildingType());

        assertEquals(new BigDecimal("0.20"), byCity.getAdjustmentPercentage());
        assertFalse(byCity.isActive());

        verify(riskRepository).save(byCity);

        assertEquals(new BigDecimal("0.20"), result.getAdjustmentPercentage());
        assertFalse(result.isActive());
    }

    @Test
    void update_changeLevelToBUILDING_TYPE_withoutBuildingType_throws() {
        RiskFactorConfigurationUpdateDTO dto = new RiskFactorConfigurationUpdateDTO();
        dto.setLevel(RiskLevel.BUILDING_TYPE);
        dto.setBuildingType(null);
        dto.setReferenceId(null);

        when(riskRepository.findById(1L)).thenReturn(Optional.of(byCity));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> riskService.update(1L, dto));
        assertTrue(ex.getMessage().contains("buildingType is required"));

        verify(riskRepository, never()).save(any());
    }

    @Test
    void update_changeLevelToCITY_withoutReferenceId_throws() {
        RiskFactorConfigurationUpdateDTO dto = new RiskFactorConfigurationUpdateDTO();
        dto.setLevel(RiskLevel.CITY);
        dto.setReferenceId(null);

        when(riskRepository.findById(2L)).thenReturn(Optional.of(byType));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> riskService.update(2L, dto));
        assertTrue(ex.getMessage().contains("referenceId is required"));

        verify(riskRepository, never()).save(any());
    }

    @Test
    void update_changeCombination_toBUILDING_TYPE_withBuildingType_saves() {
        RiskFactorConfigurationUpdateDTO dto = new RiskFactorConfigurationUpdateDTO();
        dto.setLevel(RiskLevel.BUILDING_TYPE);
        dto.setBuildingType(BuildingType.INDUSTRIAL);
        dto.setReferenceId(null);

        when(riskRepository.findById(1L)).thenReturn(Optional.of(byCity));
        when(riskRepository.save(any(RiskFactorConfiguration.class))).thenAnswer(inv -> inv.getArgument(0));

        RiskFactorConfigurationViewDTO result = riskService.update(1L, dto);

        assertEquals(RiskLevel.BUILDING_TYPE, byCity.getLevel());
        assertNull(byCity.getReferenceId());
        assertEquals(BuildingType.INDUSTRIAL, byCity.getBuildingType());

        verify(riskRepository).save(byCity);

        assertEquals(RiskLevel.BUILDING_TYPE, result.getLevel());
        assertNull(result.getReferenceId());
        assertEquals(BuildingType.INDUSTRIAL, result.getBuildingType());
    }

    @Test
    void setActive_setsActiveAndSaves() {
        when(riskRepository.findById(2L)).thenReturn(Optional.of(byType));
        when(riskRepository.save(any(RiskFactorConfiguration.class))).thenAnswer(inv -> inv.getArgument(0));

        RiskFactorConfigurationViewDTO result = riskService.setActive(2L, true);

        assertTrue(byType.isActive());
        assertTrue(result.isActive());
        verify(riskRepository).save(byType);
    }

    @Test
    void setActive_notFound_throws() {
        when(riskRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> riskService.setActive(404L, true));
        verify(riskRepository, never()).save(any());
    }

    @Test
    void getConfiguration_found_returnsEntity() {
        when(riskRepository.findById(1L)).thenReturn(Optional.of(byCity));

        RiskFactorConfiguration r = riskService.getConfiguration(1L);

        assertSame(byCity, r);
    }

    @Test
    void getConfiguration_notFound_throws() {
        when(riskRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> riskService.getConfiguration(404L));
    }
}
