package learning.assignment_insurance.service.metadata.currency;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.metadata.currency.CurrencyCreateDTO;
import learning.assignment_insurance.dto.metadata.currency.CurrencyUpdateDTO;
import learning.assignment_insurance.dto.metadata.currency.CurrencyViewDTO;
import learning.assignment_insurance.model.entity.metadata.Currency;
import learning.assignment_insurance.repository.CurrencyRepository;
import learning.assignment_insurance.repository.PolicyRepository;
import learning.assignment_insurance.generated.model.PolicyStatus;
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
class CurrencyServiceImplTest {

    @Mock private CurrencyRepository currencyRepository;
    @Mock private PolicyRepository policyRepository;

    @InjectMocks
    private CurrencyServiceImpl currencyService;

    private Currency eur;
    private Currency ron;

    @BeforeEach
    void setup() {
        eur = new Currency();
        eur.setId(1L);
        eur.setCode("EUR");
        eur.setName("Euro");
        eur.setExchangeRateToBase(new BigDecimal("4.95"));
        eur.setActive(true);

        ron = new Currency();
        ron.setId(2L);
        ron.setCode("RON");
        ron.setName("Leu");
        ron.setExchangeRateToBase(new BigDecimal("1.00"));
        ron.setActive(true);
    }

    @Test
    void listAll_returnsMappedDTOs() {
        when(currencyRepository.findAll()).thenReturn(List.of(eur, ron));

        List<CurrencyViewDTO> result = currencyService.listAll();

        assertEquals(2, result.size());
        assertEquals("EUR", result.get(0).getCode());
        assertEquals("RON", result.get(1).getCode());
        verify(currencyRepository).findAll();
    }

    @Test
    void getCurrencyView_found_returnsDTO() {
        when(currencyRepository.findById(1L)).thenReturn(Optional.of(eur));

        CurrencyViewDTO dto = currencyService.getCurrencyView(1L);

        assertEquals(1L, dto.getId());
        assertEquals("EUR", dto.getCode());
        assertEquals("Euro", dto.getName());
        assertEquals(new BigDecimal("4.95"), dto.getExchangeRateToBase());
        assertTrue(dto.isActive());
    }

    @Test
    void getCurrencyView_notFound_throws() {
        when(currencyRepository.findById(404L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> currencyService.getCurrencyView(404L));

        assertTrue(ex.getMessage().contains("Currency not found: 404"));
    }

    @Test
    void create_happyPath_normalizesCodeAndName_andSaves() {
        CurrencyCreateDTO dto = new CurrencyCreateDTO();
        dto.setCode(" eur ");
        dto.setName("  Euro  ");
        dto.setExchangeRateToBase(new BigDecimal("4.95"));
        dto.setActive(true);

        when(currencyRepository.findByCodeIgnoreCase(" eur ")).thenReturn(Optional.empty());
        when(currencyRepository.save(any(Currency.class))).thenAnswer(inv -> {
            Currency saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        CurrencyViewDTO result = currencyService.create(dto);

        ArgumentCaptor<Currency> captor = ArgumentCaptor.forClass(Currency.class);
        verify(currencyRepository).save(captor.capture());
        Currency toSave = captor.getValue();

        assertEquals("EUR", toSave.getCode());          // trim + upper
        assertEquals("Euro", toSave.getName());         // trim
        assertEquals(new BigDecimal("4.95"), toSave.getExchangeRateToBase());
        assertTrue(toSave.isActive());

        assertEquals(10L, result.getId());
        assertEquals("EUR", result.getCode());
    }

    @Test
    void create_activeNull_defaultsToFalse() {
        CurrencyCreateDTO dto = new CurrencyCreateDTO();
        dto.setCode("usd");
        dto.setName("US Dollar");
        dto.setExchangeRateToBase(new BigDecimal("4.60"));
        dto.setActive(null); // should become false

        when(currencyRepository.findByCodeIgnoreCase("usd")).thenReturn(Optional.empty());
        when(currencyRepository.save(any(Currency.class))).thenAnswer(inv -> inv.getArgument(0));

        CurrencyViewDTO result = currencyService.create(dto);

        ArgumentCaptor<Currency> captor = ArgumentCaptor.forClass(Currency.class);
        verify(currencyRepository).save(captor.capture());
        assertFalse(captor.getValue().isActive());
        assertFalse(result.isActive());
    }

    @Test
    void create_duplicateCode_throws() {
        CurrencyCreateDTO dto = new CurrencyCreateDTO();
        dto.setCode("EUR");
        dto.setName("Euro");
        dto.setExchangeRateToBase(new BigDecimal("4.95"));
        dto.setActive(true);

        when(currencyRepository.findByCodeIgnoreCase("EUR")).thenReturn(Optional.of(eur));

        assertThrows(EntityExistsException.class, () -> currencyService.create(dto));
        verify(currencyRepository, never()).save(any());
    }

    @Test
    void update_happyPath_updatesOnlyProvidedFields_andSaves() {
        CurrencyUpdateDTO dto = new CurrencyUpdateDTO();
        dto.setName("  Euro Updated ");
        dto.setExchangeRateToBase(new BigDecimal("5.10"));
        dto.setActive(true);

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(eur));
        when(currencyRepository.save(any(Currency.class))).thenAnswer(inv -> inv.getArgument(0));

        CurrencyViewDTO result = currencyService.update(1L, dto);

        assertEquals("Euro Updated", eur.getName());
        assertEquals(new BigDecimal("5.10"), eur.getExchangeRateToBase());
        assertTrue(eur.isActive());
        assertEquals("Euro Updated", result.getName());
        verify(currencyRepository).save(eur);
        verify(policyRepository, never()).existsByCurrencyIdAndStatus(anyLong(), any()); // no deactivation path
    }

    @Test
    void update_notFound_throws() {
        when(currencyRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> currencyService.update(404L, new CurrencyUpdateDTO()));
        verify(currencyRepository, never()).save(any());
    }

    @Test
    void update_activeFalse_whenUsedByActivePolicies_throws_andDoesNotSave() {
        CurrencyUpdateDTO dto = new CurrencyUpdateDTO();
        dto.setActive(false);

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(eur));
        when(policyRepository.existsByCurrencyIdAndStatus(1L, PolicyStatus.ACTIVE)).thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> currencyService.update(1L, dto));
        assertTrue(ex.getMessage().contains("Cannot deactivate currency"));

        verify(currencyRepository, never()).save(any());
        assertTrue(eur.isActive()); // unchanged
    }

    @Test
    void update_activeFalse_whenNotUsed_deactivates_andSaves() {
        CurrencyUpdateDTO dto = new CurrencyUpdateDTO();
        dto.setActive(false);

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(eur));
        when(policyRepository.existsByCurrencyIdAndStatus(1L, PolicyStatus.ACTIVE)).thenReturn(false);
        when(currencyRepository.save(any(Currency.class))).thenAnswer(inv -> inv.getArgument(0));

        CurrencyViewDTO result = currencyService.update(1L, dto);

        assertFalse(eur.isActive());
        assertFalse(result.isActive());
        verify(currencyRepository).save(eur);
        verify(policyRepository).existsByCurrencyIdAndStatus(1L, PolicyStatus.ACTIVE);
    }

    @Test
    void update_blankName_isIgnored() {
        CurrencyUpdateDTO dto = new CurrencyUpdateDTO();
        dto.setName("   "); // should be ignored

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(eur));
        when(currencyRepository.save(any(Currency.class))).thenAnswer(inv -> inv.getArgument(0));

        CurrencyViewDTO result = currencyService.update(1L, dto);

        assertEquals("Euro", eur.getName()); // unchanged
        assertEquals("Euro", result.getName());
        verify(currencyRepository).save(eur);
    }

    @Test
    void setActive_true_activatesAndSaves() {
        eur.setActive(false);

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(eur));
        when(currencyRepository.save(any(Currency.class))).thenAnswer(inv -> inv.getArgument(0));

        CurrencyViewDTO result = currencyService.setActive(1L, true);

        assertTrue(eur.isActive());
        assertTrue(result.isActive());
        verify(currencyRepository).save(eur);
        verify(policyRepository, never()).existsByCurrencyIdAndStatus(anyLong(), any()); // only checked on deactivation
    }

    @Test
    void setActive_false_whenUsedByActivePolicies_throws() {
        when(currencyRepository.findById(1L)).thenReturn(Optional.of(eur));
        when(policyRepository.existsByCurrencyIdAndStatus(1L, PolicyStatus.ACTIVE)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> currencyService.setActive(1L, false));
        verify(currencyRepository, never()).save(any());
    }

    @Test
    void setActive_false_whenNotUsed_deactivatesAndSaves() {
        when(currencyRepository.findById(1L)).thenReturn(Optional.of(eur));
        when(policyRepository.existsByCurrencyIdAndStatus(1L, PolicyStatus.ACTIVE)).thenReturn(false);
        when(currencyRepository.save(any(Currency.class))).thenAnswer(inv -> inv.getArgument(0));

        CurrencyViewDTO result = currencyService.setActive(1L, false);

        assertFalse(result.isActive());
        verify(currencyRepository).save(eur);
        verify(policyRepository).existsByCurrencyIdAndStatus(1L, PolicyStatus.ACTIVE);
    }

    @Test
    void getCurrency_found_returnsEntity() {
        when(currencyRepository.findById(1L)).thenReturn(Optional.of(eur));

        Currency c = currencyService.getCurrency(1L);

        assertSame(eur, c);
    }

    @Test
    void getCurrency_notFound_throws() {
        when(currencyRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> currencyService.getCurrency(404L));
    }

    @Test
    void mapToView_mapsAllFields() {
        CurrencyViewDTO dto = currencyService.mapToView(eur);

        assertEquals(1L, dto.getId());
        assertEquals("EUR", dto.getCode());
        assertEquals("Euro", dto.getName());
        assertEquals(new BigDecimal("4.95"), dto.getExchangeRateToBase());
        assertTrue(dto.isActive());
    }
}
