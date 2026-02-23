package learning.assignment_insurance.service.policy.reports;

import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.generated.model.PolicyStatus;
import learning.assignment_insurance.repository.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

@DataJpaTest
class PolicyRepositoryReportByCountryTest {

    @Autowired
    PolicyRepository repository;

    @Autowired
    TestEntityManager em;

    @Test
    void reportByCountry_groupsAndFiltersCorrectly() {

        var context = ReportsTestDataFactory.createFullGraph(em);

        // INCLUDED (RO, EUR)
        ReportsTestDataFactory.persistPolicy(em, context, "P1",
                context.roResidential1, context.eur,
                PolicyStatus.ACTIVE, "100.00", "2026-01-10");

        ReportsTestDataFactory.persistPolicy(em, context, "P2",
                context.roResidential2, context.eur,
                PolicyStatus.ACTIVE, "50.00", "2026-01-15");

        // EXCLUDED (status)
        ReportsTestDataFactory.persistPolicy(em, context, "P3",
                context.roResidential1, context.eur,
                PolicyStatus.CANCELLED, "999.00", "2026-01-20");

        // EXCLUDED (buildingType)
        ReportsTestDataFactory.persistPolicy(em, context, "P4",
                context.deOffice, context.eur,
                PolicyStatus.ACTIVE, "777.00", "2026-01-10");

        // EXCLUDED (currency)
        ReportsTestDataFactory.persistPolicy(em, context, "P5",
                context.roResidential1, context.usd,
                PolicyStatus.ACTIVE, "888.00", "2026-01-10");

        em.flush();
        em.clear();

        List<PolicyRepository.CountryRow> result =
                repository.reportByCountry(
                        LocalDate.of(2026,1,1),
                        LocalDate.of(2026,1,31),
                        PolicyStatus.ACTIVE,
                        "EUR",
                        BuildingType.RESIDENTIAL
                );

        assertThat(result).hasSize(1);

        var row = result.get(0);
        assertThat(row.getCountryName()).isEqualTo("Romania");
        assertThat(row.getPolicyCount()).isEqualTo(2L);
        assertThat(row.getTotalFinalPremium()).isEqualByComparingTo("150.00");
        assertThat(row.getTotalFinalPremiumInBaseCurrency())
                .isEqualByComparingTo("750.0000"); // 150 * 5.0000
    }
}