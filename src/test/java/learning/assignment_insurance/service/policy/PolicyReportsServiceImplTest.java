package learning.assignment_insurance.service.policy;

import jakarta.validation.ValidationException;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.generated.model.PolicyStatus;
import learning.assignment_insurance.repository.PolicyRepository;
import learning.assignment_insurance.service.policy.reports.PolicyReportsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyReportsServiceImplTest {

    @Mock
    private PolicyRepository policyRepository;

    private PolicyReportsServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PolicyReportsServiceImpl(policyRepository);
    }

    // helpers
    private static PolicyRepository.CountryRow countryRow(
            Long countryId, String countryName, String currency,
            long policyCount, BigDecimal total, BigDecimal totalInBase
    ) {
        return new PolicyRepository.CountryRow() {
            @Override public Long getCountryId() { return countryId; }
            @Override public String getCountryName() { return countryName; }
            @Override public String getCurrency() { return currency; }
            @Override public Long getPolicyCount() { return policyCount; }
            @Override public BigDecimal getTotalFinalPremium() { return total; }
            @Override public BigDecimal getTotalFinalPremiumInBaseCurrency() { return totalInBase; }
        };
    }

    private static PolicyRepository.CountyRow countyRow(
            Long countryId, String countryName, Long countyId, String countyName, String currency,
            long policyCount, BigDecimal total, BigDecimal totalInBase
    ) {
        return new PolicyRepository.CountyRow() {
            @Override public Long getCountryId() { return countryId; }
            @Override public String getCountryName() { return countryName; }
            @Override public Long getCountyId() { return countyId; }
            @Override public String getCountyName() { return countyName; }
            @Override public String getCurrency() { return currency; }
            @Override public Long getPolicyCount() { return policyCount; }
            @Override public BigDecimal getTotalFinalPremium() { return total; }
            @Override public BigDecimal getTotalFinalPremiumInBaseCurrency() { return totalInBase; }
        };
    }

    private static PolicyRepository.CityRow cityRow(
            Long countryId, String countryName, Long countyId, String countyName,
            Long cityId, String cityName, String currency,
            long policyCount, BigDecimal total, BigDecimal totalInBase
    ) {
        return new PolicyRepository.CityRow() {
            @Override public Long getCountryId() { return countryId; }
            @Override public String getCountryName() { return countryName; }
            @Override public Long getCountyId() { return countyId; }
            @Override public String getCountyName() { return countyName; }
            @Override public Long getCityId() { return cityId; }
            @Override public String getCityName() { return cityName; }
            @Override public String getCurrency() { return currency; }
            @Override public Long getPolicyCount() { return policyCount; }
            @Override public BigDecimal getTotalFinalPremium() { return total; }
            @Override public BigDecimal getTotalFinalPremiumInBaseCurrency() { return totalInBase; }
        };
    }

    private static PolicyRepository.BrokerRow brokerRow(
            Long brokerId, String brokerCode, String brokerName, String username,
            String currency, long policyCount, BigDecimal total, BigDecimal totalInBase
    ) {
        return new PolicyRepository.BrokerRow() {
            @Override public Long getBrokerId() { return brokerId; }
            @Override public String getBrokerCode() { return brokerCode; }
            @Override public String getBrokerName() { return brokerName; }
            @Override public String getUsername() { return username; }
            @Override public String getCurrency() { return currency; }
            @Override public Long getPolicyCount() { return policyCount; }
            @Override public BigDecimal getTotalFinalPremium() { return total; }
            @Override public BigDecimal getTotalFinalPremiumInBaseCurrency() { return totalInBase; }
        };
    }

    @Test
    void getPolicyReportByCountry_mapsRowsCorrectly() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 1, 31);

        when(policyRepository.reportByCountry(from, to, PolicyStatus.ACTIVE, "EUR", BuildingType.RESIDENTIAL))
                .thenReturn(List.of(
                        countryRow(1L, "Romania", "EUR", 2L,
                                new BigDecimal("120.50"), new BigDecimal("600.00"))
                ));

        List<PolicyReportByCountryRow> result = service.getPolicyReportByCountry(
                from, to, PolicyStatus.ACTIVE, "EUR", BuildingType.RESIDENTIAL
        );

        assertThat(result).hasSize(1);
        PolicyReportByCountryRow r = result.get(0);
        assertThat(r.getCountryId()).isEqualTo(1L);
        assertThat(r.getCountryName()).isEqualTo("Romania");
        assertThat(r.getCurrency()).isEqualTo("EUR");
        assertThat(r.getPolicyCount()).isEqualTo(2L);
        assertThat(r.getTotalFinalPremium()).isEqualByComparingTo("120.50");
        assertThat(r.getTotalFinalPremiumInBaseCurrency()).isEqualByComparingTo("600.00");

        verify(policyRepository).reportByCountry(from, to, PolicyStatus.ACTIVE, "EUR", BuildingType.RESIDENTIAL);
        verifyNoMoreInteractions(policyRepository);
    }

    @Test
    void getPolicyReportByCountry_allowsNullFilters_andPassesThrough() {
        when(policyRepository.reportByCountry(null, null, null, null, null))
                .thenReturn(List.of());

        List<PolicyReportByCountryRow> result = service.getPolicyReportByCountry(
                null, null, null, null, null
        );

        assertThat(result).isEmpty();
        verify(policyRepository).reportByCountry(null, null, null, null, null);
    }

    @Test
    void getPolicyReportByCountry_invalidRange_throws_andDoesNotHitRepository() {
        LocalDate from = LocalDate.of(2026, 2, 10);
        LocalDate to = LocalDate.of(2026, 2, 1);

        assertThatThrownBy(() -> service.getPolicyReportByCountry(from, to, null, null, null))
                .isInstanceOf(ValidationException.class)
                .hasMessage("'from' must be <= 'to'");

        verifyNoInteractions(policyRepository);
    }

    @Test
    void getPolicyReportByCounty_mapsRowsCorrectly() {
        when(policyRepository.reportByCounty(null, null, PolicyStatus.EXPIRED, "USD", BuildingType.OFFICE))
                .thenReturn(List.of(
                        countyRow(1L, "RO", 10L, "Cluj", "USD", 3L,
                                new BigDecimal("300.00"), new BigDecimal("1500.00"))
                ));

        List<PolicyReportByCountyRow> result = service.getPolicyReportByCounty(
                null, null, PolicyStatus.EXPIRED, "USD", BuildingType.OFFICE
        );

        assertThat(result).hasSize(1);
        PolicyReportByCountyRow r = result.get(0);
        assertThat(r.getCountryId()).isEqualTo(1L);
        assertThat(r.getCountyId()).isEqualTo(10L);
        assertThat(r.getCountyName()).isEqualTo("Cluj");
        assertThat(r.getCurrency()).isEqualTo("USD");
        assertThat(r.getPolicyCount()).isEqualTo(3L);
        assertThat(r.getTotalFinalPremium()).isEqualByComparingTo("300.00");
        assertThat(r.getTotalFinalPremiumInBaseCurrency()).isEqualByComparingTo("1500.00");
    }

    @Test
    void getPolicyReportByCity_mapsRowsCorrectly() {
        when(policyRepository.reportByCity(null, null, null, null, BuildingType.INDUSTRIAL))
                .thenReturn(List.of(
                        cityRow(1L, "RO", 10L, "Cluj", 100L, "Cluj-Napoca", "EUR",
                                1L, new BigDecimal("99.99"), new BigDecimal("500.00"))
                ));

        List<PolicyReportByCityRow> result = service.getPolicyReportByCity(
                null, null, null, null, BuildingType.INDUSTRIAL
        );

        assertThat(result).hasSize(1);
        PolicyReportByCityRow r = result.get(0);
        assertThat(r.getCityId()).isEqualTo(100L);
        assertThat(r.getCityName()).isEqualTo("Cluj-Napoca");
        assertThat(r.getCountyId()).isEqualTo(10L);
        assertThat(r.getCurrency()).isEqualTo("EUR");
    }

    @Test
    void getPolicyReportByBroker_mapsRowsCorrectly() {
        LocalDate from = LocalDate.of(2026, 1, 1);
        LocalDate to = LocalDate.of(2026, 12, 31);

        when(policyRepository.reportByBroker(from, to, PolicyStatus.CANCELLED, null, null))
                .thenReturn(List.of(
                        brokerRow(7L, "BRK-01", "Acme Broker", "acme.user",
                                "EUR", 5L, new BigDecimal("500.00"), new BigDecimal("2500.00"))
                ));

        List<PolicyReportByBrokerRow> result = service.getPolicyReportByBroker(
                from, to, PolicyStatus.CANCELLED, null, null
        );

        assertThat(result).hasSize(1);
        PolicyReportByBrokerRow r = result.get(0);
        assertThat(r.getBrokerId()).isEqualTo(7L);
        assertThat(r.getBrokerCode()).isEqualTo("BRK-01");
        assertThat(r.getBrokerName()).isEqualTo("Acme Broker");
        assertThat(r.getCurrency()).isEqualTo("EUR");
        assertThat(r.getPolicyCount()).isEqualTo(5L);
    }

    @Test
    void getPolicyReportByBroker_passesExactParams_toRepository() {
        LocalDate from = LocalDate.of(2026, 2, 1);
        LocalDate to = LocalDate.of(2026, 2, 10);

        when(policyRepository.reportByBroker(any(), any(), any(), any(), any()))
                .thenReturn(List.of());

        service.getPolicyReportByBroker(from, to, PolicyStatus.ACTIVE, "EUR", BuildingType.RESIDENTIAL);

        ArgumentCaptor<LocalDate> fromCap = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<LocalDate> toCap = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<PolicyStatus> stCap = ArgumentCaptor.forClass(PolicyStatus.class);
        ArgumentCaptor<String> curCap = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<BuildingType> btCap = ArgumentCaptor.forClass(BuildingType.class);

        verify(policyRepository).reportByBroker(fromCap.capture(), toCap.capture(), stCap.capture(), curCap.capture(), btCap.capture());

        assertThat(fromCap.getValue()).isEqualTo(from);
        assertThat(toCap.getValue()).isEqualTo(to);
        assertThat(stCap.getValue()).isEqualTo(PolicyStatus.ACTIVE);
        assertThat(curCap.getValue()).isEqualTo("EUR");
        assertThat(btCap.getValue()).isEqualTo(BuildingType.RESIDENTIAL);
    }
}