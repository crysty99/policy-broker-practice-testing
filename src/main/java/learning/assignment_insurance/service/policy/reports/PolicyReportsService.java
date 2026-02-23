package learning.assignment_insurance.service.policy.reports;

import learning.assignment_insurance.generated.model.*;

import java.time.LocalDate;
import java.util.List;

public interface PolicyReportsService {

    List<PolicyReportByCountryRow> getPolicyReportByCountry(LocalDate from, LocalDate to,
                                                            PolicyStatus status, String currency,
                                                            BuildingType buildingType);

    List<PolicyReportByCountyRow> getPolicyReportByCounty(LocalDate from, LocalDate to,
                                                          PolicyStatus status, String currency,
                                                          BuildingType buildingType);

    List<PolicyReportByCityRow> getPolicyReportByCity(LocalDate from, LocalDate to,
                                                      PolicyStatus status, String currency,
                                                      BuildingType buildingType);

    List<PolicyReportByBrokerRow> getPolicyReportByBroker(LocalDate from, LocalDate to,
                                                          PolicyStatus status, String currency,
                                                          BuildingType buildingType);
}