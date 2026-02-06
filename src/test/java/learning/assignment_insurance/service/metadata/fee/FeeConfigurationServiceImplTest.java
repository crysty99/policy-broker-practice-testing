package learning.assignment_insurance.service.metadata.fee;

import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationCreateDTO;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationUpdateDTO;
import learning.assignment_insurance.dto.metadata.fee.FeeConfigurationViewDTO;
import learning.assignment_insurance.model.entity.metadata.FeeConfiguration;
import learning.assignment_insurance.repository.FeeConfigurationRepository;
import learning.assignment_insurance.util.FeeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeeConfigurationServiceImplTest {

    @Mock
    private FeeConfigurationRepository feeRepository;

    @InjectMocks
    private FeeConfigurationServiceImpl feeService;

    private FeeConfiguration fee1;
    private FeeConfiguration fee2;

    @BeforeEach
    void setup() {
        fee1 = new FeeConfiguration();
        fee1.setId(1L);
        fee1.setName("Standard broker fee");
        fee1.setType(FeeType.BROKER_COMMISSION);
        fee1.setPercentage(new BigDecimal("0.10"));
        fee1.setEffectiveFrom(LocalDate.of(2026, 1, 1));
        fee1.setEffectiveTo(LocalDate.of(2026, 12, 31));
        fee1.setActive(true);

        fee2 = new FeeConfiguration();
        fee2.setId(2L);
        fee2.setName("Earthquake adjustment");
        fee2.setType(FeeType.RISK_ADJUSTMENT);
        fee2.setPercentage(new BigDecimal("0.05"));
        fee2.setEffectiveFrom(LocalDate.of(2026, 2, 1));
        fee2.setEffectiveTo(null);
        fee2.setActive(false);
    }

    @Test
    void listAll_returnsMappedDTOs() {
        when(feeRepository.findAll()).thenReturn(List.of(fee1, fee2));

        List<FeeConfigurationViewDTO> result = feeService.listAll();

        assertEquals(2, result.size());
        assertEquals(1L, result.get(0).getId());
        assertEquals("Standard broker fee", result.get(0).getName());
        assertEquals(2L, result.get(1).getId());
        assertEquals("Earthquake adjustment", result.get(1).getName());
        verify(feeRepository).findAll();
    }

    @Test
    void getConfigurationView_found_returnsDTO() {
        when(feeRepository.findById(1L)).thenReturn(Optional.of(fee1));

        FeeConfigurationViewDTO dto = feeService.getConfigurationView(1L);

        assertEquals(1L, dto.getId());
        assertEquals("Standard broker fee", dto.getName());
        assertEquals(new BigDecimal("0.10"), dto.getPercentage());
        assertTrue(dto.isActive());
    }

    @Test
    void getConfigurationView_notFound_throws() {
        when(feeRepository.findById(404L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> feeService.getConfigurationView(404L));

        assertTrue(ex.getMessage().contains("FeeConfiguration not found: 404"));
    }

    @Test
    void create_happyPath_trimsName_setsActiveDefaultFalse_whenNull() {
        FeeConfigurationCreateDTO dto = new FeeConfigurationCreateDTO();
        dto.setName("  Standard fee  ");
        dto.setType(FeeType.BROKER_COMMISSION);
        dto.setPercentage(new BigDecimal("0.10"));
        dto.setEffectiveFrom(LocalDate.of(2026, 1, 1));
        dto.setEffectiveTo(LocalDate.of(2026, 12, 31));
        dto.setActive(null); // => false

        when(feeRepository.save(any(FeeConfiguration.class))).thenAnswer(inv -> {
            FeeConfiguration saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        FeeConfigurationViewDTO result = feeService.create(dto);

        ArgumentCaptor<FeeConfiguration> captor = ArgumentCaptor.forClass(FeeConfiguration.class);
        verify(feeRepository).save(captor.capture());

        FeeConfiguration toSave = captor.getValue();
        assertEquals("Standard fee", toSave.getName()); // trimmed
        assertEquals(new BigDecimal("0.10"), toSave.getPercentage());
        assertEquals(LocalDate.of(2026, 1, 1), toSave.getEffectiveFrom());
        assertEquals(LocalDate.of(2026, 12, 31), toSave.getEffectiveTo());
        assertFalse(toSave.isActive());

        assertEquals(10L, result.getId());
        assertEquals("Standard fee", result.getName());
        assertFalse(result.isActive());
    }

    @Test
    void create_activeTrue_setsActiveTrue() {
        FeeConfigurationCreateDTO dto = new FeeConfigurationCreateDTO();
        dto.setName("Fee");
        dto.setPercentage(new BigDecimal("0.01"));
        dto.setEffectiveFrom(LocalDate.of(2026, 1, 1));
        dto.setEffectiveTo(null);
        dto.setActive(true);

        when(feeRepository.save(any(FeeConfiguration.class))).thenAnswer(inv -> inv.getArgument(0));

        FeeConfigurationViewDTO result = feeService.create(dto);

        ArgumentCaptor<FeeConfiguration> captor = ArgumentCaptor.forClass(FeeConfiguration.class);
        verify(feeRepository).save(captor.capture());
        assertTrue(captor.getValue().isActive());
        assertTrue(result.isActive());
    }

    @Test
    void update_happyPath_updatesOnlyProvidedFields_andSaves() {
        FeeConfigurationUpdateDTO dto = new FeeConfigurationUpdateDTO();
        dto.setName("  Updated name ");
        dto.setPercentage(new BigDecimal("0.12"));
        dto.setEffectiveTo(LocalDate.of(2027, 1, 1));
        dto.setActive(false);

        when(feeRepository.findById(1L)).thenReturn(Optional.of(fee1));
        when(feeRepository.save(any(FeeConfiguration.class))).thenAnswer(inv -> inv.getArgument(0));

        FeeConfigurationViewDTO result = feeService.update(1L, dto);

        assertEquals("Updated name", fee1.getName());
        assertEquals(new BigDecimal("0.12"), fee1.getPercentage());
        assertEquals(LocalDate.of(2027, 1, 1), fee1.getEffectiveTo());
        assertFalse(fee1.isActive());

        verify(feeRepository).save(fee1);

        assertEquals("Updated name", result.getName());
        assertFalse(result.isActive());
    }

    @Test
    void update_blankName_isIgnored() {
        FeeConfigurationUpdateDTO dto = new FeeConfigurationUpdateDTO();
        dto.setName("   "); // ignored
        dto.setPercentage(new BigDecimal("0.11"));

        when(feeRepository.findById(1L)).thenReturn(Optional.of(fee1));
        when(feeRepository.save(any(FeeConfiguration.class))).thenAnswer(inv -> inv.getArgument(0));

        FeeConfigurationViewDTO result = feeService.update(1L, dto);

        assertEquals("Standard broker fee", fee1.getName()); // unchanged
        assertEquals(new BigDecimal("0.11"), fee1.getPercentage());
        verify(feeRepository).save(fee1);
        assertEquals("Standard broker fee", result.getName());
    }

    @Test
    void update_notFound_throws() {
        when(feeRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> feeService.update(404L, new FeeConfigurationUpdateDTO()));

        verify(feeRepository, never()).save(any());
    }

    @Test
    void update_nullDTOFields_keepsExistingValues() {
        FeeConfigurationUpdateDTO dto = new FeeConfigurationUpdateDTO(); // all null

        when(feeRepository.findById(1L)).thenReturn(Optional.of(fee1));
        when(feeRepository.save(any(FeeConfiguration.class))).thenAnswer(inv -> inv.getArgument(0));

        FeeConfigurationViewDTO result = feeService.update(1L, dto);

        assertEquals("Standard broker fee", fee1.getName());
        assertEquals(new BigDecimal("0.10"), fee1.getPercentage());
        assertEquals(LocalDate.of(2026, 1, 1), fee1.getEffectiveFrom());
        assertEquals(LocalDate.of(2026, 12, 31), fee1.getEffectiveTo());
        assertTrue(fee1.isActive());

        verify(feeRepository).save(fee1);
        assertEquals("Standard broker fee", result.getName());
        assertTrue(result.isActive());
    }

    @Test
    void setActive_setsActiveAndSaves() {
        when(feeRepository.findById(1L)).thenReturn(Optional.of(fee1));
        when(feeRepository.save(any(FeeConfiguration.class))).thenAnswer(inv -> inv.getArgument(0));

        FeeConfigurationViewDTO result = feeService.setActive(1L, false);

        assertFalse(fee1.isActive());
        assertFalse(result.isActive());
        verify(feeRepository).save(fee1);
    }

    @Test
    void setActive_notFound_throws() {
        when(feeRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> feeService.setActive(404L, true));
        verify(feeRepository, never()).save(any());
    }

    @Test
    void getConfiguration_found_returnsEntity() {
        when(feeRepository.findById(1L)).thenReturn(Optional.of(fee1));

        FeeConfiguration result = feeService.getConfiguration(1L);

        assertSame(fee1, result);
    }

    @Test
    void getConfiguration_notFound_throws() {
        when(feeRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> feeService.getConfiguration(404L));
    }

    @Test
    void mapToView_mapsAllFields() {
        FeeConfigurationViewDTO dto = feeService.mapToView(fee1);

        assertEquals(1L, dto.getId());
        assertEquals("Standard broker fee", dto.getName());
        assertEquals(new BigDecimal("0.10"), dto.getPercentage());
        assertEquals(LocalDate.of(2026, 1, 1), dto.getEffectiveFrom());
        assertEquals(LocalDate.of(2026, 12, 31), dto.getEffectiveTo());
        assertTrue(dto.isActive());
    }
}
