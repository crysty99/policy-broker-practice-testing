package learning.assignment_insurance.controller;

import learning.assignment_insurance.generated.api.PolicyReportsApi;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.service.policy.reports.PolicyReportsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Validated
@RestController
@PreAuthorize("hasRole('ADMIN')")
public class ReportController implements PolicyReportsApi {

    private final PolicyReportsService policyReportsService;

    @Autowired
    public ReportController(PolicyReportsService policyReportsService) {
        this.policyReportsService = policyReportsService;
    }

    @Override
    public ResponseEntity<List<PolicyReportByCountryRow>> getPolicyReportByCountry(
            LocalDate from,
            LocalDate to,
            PolicyStatus status,
            String currency,
            BuildingType buildingType
    ) {
        return ResponseEntity.ok(policyReportsService.getPolicyReportByCountry(from, to, status, currency, buildingType));
    }

    @Override
    public ResponseEntity<List<PolicyReportByCountyRow>> getPolicyReportByCounty(
            LocalDate from,
            LocalDate to,
            PolicyStatus status,
            String currency,
            BuildingType buildingType
    ) {
        return ResponseEntity.ok(policyReportsService.getPolicyReportByCounty(from, to, status, currency, buildingType));
    }

    @Override
    public ResponseEntity<List<PolicyReportByCityRow>> getPolicyReportByCity(
            LocalDate from,
            LocalDate to,
            PolicyStatus status,
            String currency,
            BuildingType buildingType
    ) {
        return ResponseEntity.ok(policyReportsService.getPolicyReportByCity(from, to, status, currency, buildingType));
    }

    @Override
    public ResponseEntity<List<PolicyReportByBrokerRow>> getPolicyReportByBroker(
            LocalDate from,
            LocalDate to,
            PolicyStatus status,
            String currency,
            BuildingType buildingType
    ) {
        return ResponseEntity.ok(policyReportsService.getPolicyReportByBroker(from, to, status, currency, buildingType));
    }
}
