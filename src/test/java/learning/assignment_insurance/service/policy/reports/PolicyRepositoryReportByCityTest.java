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
class PolicyRepositoryReportByCityTest {

    @Autowired
    PolicyRepository repository;

    @Autowired
    TestEntityManager em;

    @Test
    void reportByCity_groupsCorrectly() {

        var ctx = ReportsTestDataFactory.createFullGraph(em);

        ReportsTestDataFactory.persistPolicy(em, ctx, "P1",
                ctx.roResidential1, ctx.eur,
                PolicyStatus.ACTIVE, "100.00", "2026-01-10");

        em.flush();
        em.clear();

        var result = repository.reportByCity(
                null, null,
                PolicyStatus.ACTIVE,
                "EUR",
                BuildingType.RESIDENTIAL
        );

        assertThat(result).hasSize(1);

        var row = result.get(0);
        assertThat(row.getCityName()).isEqualTo("Cluj-Napoca");
        assertThat(row.getPolicyCount()).isEqualTo(1L);
    }
}