package learning.assignment_insurance.service.policy.reports;

import jakarta.validation.ValidationException;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.repository.PolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
//@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PolicyReportsServiceImpl implements PolicyReportsService {

    private final PolicyRepository policyRepository;

    @Autowired
    public PolicyReportsServiceImpl(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @Override
    public List<PolicyReportByCountryRow> getPolicyReportByCountry(LocalDate from, LocalDate to,
                                                                   PolicyStatus status, String currency,
                                                                   BuildingType buildingType) {
        validateRange(from, to);
        return policyRepository.reportByCountry(from, to, status, currency, buildingType)
                .stream()
                .map(r -> new PolicyReportByCountryRow()
                        .countryId(r.getCountryId())
                        .countryName(r.getCountryName())
                        .currency(r.getCurrency())
                        .policyCount(r.getPolicyCount())
                        .totalFinalPremium(r.getTotalFinalPremium())
                        .totalFinalPremiumInBaseCurrency(r.getTotalFinalPremiumInBaseCurrency()))
                .toList();
    }

    @Override
    public List<PolicyReportByCountyRow> getPolicyReportByCounty(LocalDate from, LocalDate to,
                                                                 PolicyStatus status, String currency,
                                                                 BuildingType buildingType) {
        validateRange(from, to);
        return policyRepository.reportByCounty(from, to, status, currency, buildingType)
                .stream()
                .map(r -> new PolicyReportByCountyRow()
                        .countryId(r.getCountryId())
                        .countyId(r.getCountyId())
                        .countyName(r.getCountyName())
                        .currency(r.getCurrency())
                        .policyCount(r.getPolicyCount())
                        .totalFinalPremium(r.getTotalFinalPremium())
                        .totalFinalPremiumInBaseCurrency(r.getTotalFinalPremiumInBaseCurrency()))
                .toList();
    }

    @Override
    public List<PolicyReportByCityRow> getPolicyReportByCity(LocalDate from, LocalDate to,
                                                             PolicyStatus status, String currency,
                                                             BuildingType buildingType) {
        validateRange(from, to);
        return policyRepository.reportByCity(from, to, status, currency, buildingType)
                .stream()
                .map(r -> new PolicyReportByCityRow()
                        .cityId(r.getCityId())
                        .cityName(r.getCityName())
                        .countyId(r.getCountyId())
                        .currency(r.getCurrency())
                        .policyCount(r.getPolicyCount())
                        .totalFinalPremium(r.getTotalFinalPremium())
                        .totalFinalPremiumInBaseCurrency(r.getTotalFinalPremiumInBaseCurrency()))
                .toList();
    }

    @Override
    public List<PolicyReportByBrokerRow> getPolicyReportByBroker(LocalDate from, LocalDate to,
                                                                 PolicyStatus status, String currency,
                                                                 BuildingType buildingType) {
        validateRange(from, to);
        return policyRepository.reportByBroker(from, to, status, currency, buildingType)
                .stream()
                .map(r -> new PolicyReportByBrokerRow()
                        .brokerId(r.getBrokerId())
                        .brokerCode(r.getBrokerCode())
                        .brokerName(r.getBrokerName())
                        .currency(r.getCurrency())
                        .policyCount(r.getPolicyCount())
                        .totalFinalPremium(r.getTotalFinalPremium())
                        .totalFinalPremiumInBaseCurrency(r.getTotalFinalPremiumInBaseCurrency()))
                .toList();
    }

    private void validateRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException("'from' must be <= 'to'");
        }
    }
}