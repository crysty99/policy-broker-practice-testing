package learning.assignment_insurance.service.policy.reports;

import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.generated.model.PolicyStatus;
import learning.assignment_insurance.repository.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PolicyRepositoryReportByBrokerTest {

    @Autowired
    PolicyRepository repository;

    @Autowired
    TestEntityManager em;

    @Test
    void reportByBroker_groupsPerBroker() {

        var ctx = ReportsTestDataFactory.createFullGraph(em);

        ReportsTestDataFactory.persistPolicy(em, ctx, "P1",
                ctx.roResidential1, ctx.eur,
                PolicyStatus.ACTIVE, "100.00", "2026-01-10");

        ReportsTestDataFactory.persistPolicy(em, ctx, "P2",
                ctx.roResidential1, ctx.eur,
                PolicyStatus.ACTIVE, "200.00", "2026-01-11");

        em.flush();
        em.clear();

        var result = repository.reportByBroker(
                null, null,
                PolicyStatus.ACTIVE,
                "EUR",
                BuildingType.RESIDENTIAL
        );

        assertThat(result).hasSize(1);

        var row = result.get(0);
        assertThat(row.getBrokerName()).isEqualTo("Broker One");
        assertThat(row.getPolicyCount()).isEqualTo(2L);
        assertThat(row.getTotalFinalPremium()).isEqualByComparingTo("300.00");
    }
}