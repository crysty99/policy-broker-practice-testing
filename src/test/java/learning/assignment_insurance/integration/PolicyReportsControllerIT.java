package learning.assignment_insurance.integration;

import jakarta.persistence.EntityManager;
import learning.assignment_insurance.generated.model.PolicyStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static learning.assignment_insurance.integration.ReportsSeedFactory.policy;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
@Transactional
class PolicyReportsControllerIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    EntityManager em;

    @Autowired
    DbCleanup dbCleanup;

    @BeforeEach
    void cleanDb() {
        dbCleanup.truncateAll();
    }

    /**
     * Seed dataset:
     * - Cluj-Napoca (RESIDENTIAL): 2 ACTIVE EUR (100,50), 1 CANCELLED EUR (999), 1 ACTIVE USD (999)
     * - Galati (RESIDENTIAL): 1 ACTIVE EUR (25)
     * - Brasov (OFFICE): 1 ACTIVE EUR (200)
     */
    private ReportsSeedFactory.Ctx seedPolicies() {
        var ctx = ReportsSeedFactory.seedReportingGraph(em);

        // Cluj-Napoca, EUR, ACTIVE: 100 + 50 = 150 (2 policies)
        policy(em, ctx, "P-001", ctx.bCluj1, ctx.broker1, ctx.eur, PolicyStatus.ACTIVE, LocalDate.of(2026, 1, 10), "100.00");
        policy(em, ctx, "P-002", ctx.bCluj2, ctx.broker1, ctx.eur, PolicyStatus.ACTIVE, LocalDate.of(2026, 1, 20), "50.00");

        // Cluj: excluded by status / currency
        policy(em, ctx, "P-003", ctx.bCluj1, ctx.broker1, ctx.eur, PolicyStatus.CANCELLED, LocalDate.of(2026, 1, 12), "999.00");
        policy(em, ctx, "P-004", ctx.bCluj1, ctx.broker1, ctx.usd, PolicyStatus.ACTIVE, LocalDate.of(2026, 1, 11), "999.00");

        // Galati, EUR, ACTIVE: 25
        policy(em, ctx, "P-005", ctx.bGalati, ctx.broker1, ctx.eur, PolicyStatus.ACTIVE, LocalDate.of(2026, 1, 15), "25.00");

        // Brasov (OFFICE), EUR, ACTIVE: 200 (broker2)
        policy(em, ctx, "P-006", ctx.bBrasovOffice, ctx.broker2, ctx.eur, PolicyStatus.ACTIVE, LocalDate.of(2026, 1, 18), "200.00");

        em.flush();
        em.clear();
        return ctx;
    }

    @Test
    void getPolicyReportByCity_aggregations_andFilters() throws Exception {
        seedPolicies();

        mvc.perform(get("/getPolicyReportByCity")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-31")
                        .param("status", "ACTIVE")
                        .param("currency", "EUR"))

                //temp
                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        System.err.println("Resolved exception:");
                        result.getResolvedException().printStackTrace();
                    } else {
                        System.err.println("No resolved exception - response status: " + result.getResponse().getStatus());
                    }
                })

                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                // Cluj-Napoca: 2 policies, total 150
                .andExpect(jsonPath("$[?(@.cityName=='Cluj-Napoca' && @.currency=='EUR')].policyCount", contains(2)))
                .andExpect(jsonPath("$[?(@.cityName=='Cluj-Napoca' && @.currency=='EUR')].totalFinalPremium", contains(150.00)))
                // Galati: 1 policy, total 25
                .andExpect(jsonPath("$[?(@.cityName=='Galati' && @.currency=='EUR')].policyCount", contains(1)))
                .andExpect(jsonPath("$[?(@.cityName=='Galati' && @.currency=='EUR')].totalFinalPremium", contains(25.00)))
                // Brasov: 1 policy, total 200 (OFFICE)
                .andExpect(jsonPath("$[?(@.cityName=='Brasov' && @.currency=='EUR')].policyCount", contains(1)))
                .andExpect(jsonPath("$[?(@.cityName=='Brasov' && @.currency=='EUR')].totalFinalPremium", contains(200.00)));

        // buildingType filter: only OFFICE => only Brasov should remain
        mvc.perform(get("/getPolicyReportByCity")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-31")
                        .param("status", "ACTIVE")
                        .param("currency", "EUR")
                        .param("buildingType", "OFFICE"))

                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        System.err.println("Resolved exception:");
                        result.getResolvedException().printStackTrace();
                    } else {
                        System.err.println("No resolved exception - response status: " + result.getResponse().getStatus());
                    }
                })

                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].cityName", is("Brasov")))
                .andExpect(jsonPath("$[0].currency", is("EUR")))
                .andExpect(jsonPath("$[0].policyCount", is(1)))
                .andExpect(jsonPath("$[0].totalFinalPremium", is(200.00)));

        // date range filter: only 2026-01-20 => only P-002 (Cluj, 50)
        mvc.perform(get("/getPolicyReportByCity")
                        .param("from", "2026-01-20")
                        .param("to", "2026-01-20")
                        .param("status", "ACTIVE")
                        .param("currency", "EUR"))

                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        System.err.println("Resolved exception:");
                        result.getResolvedException().printStackTrace();
                    } else {
                        System.err.println("No resolved exception - response status: " + result.getResponse().getStatus());
                    }
                })

                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].cityName", is("Cluj-Napoca")))
                .andExpect(jsonPath("$[0].policyCount", is(1)))
                .andExpect(jsonPath("$[0].totalFinalPremium", is(50.00)));
    }

    @Test
    void getPolicyReportByBroker_aggregations_andFilters() throws Exception {
        seedPolicies();

        mvc.perform(get("/getPolicyReportByBroker")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-31")
                        .param("status", "ACTIVE")
                        .param("currency", "EUR"))

                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        System.err.println("Resolved exception:");
                        result.getResolvedException().printStackTrace();
                    } else {
                        System.err.println("No resolved exception - response status: " + result.getResponse().getStatus());
                    }
                })

                .andExpect(status().isOk())
                // broker1 has ACTIVE EUR: 100 + 50 + 25 = 175 (3 policies)
                .andExpect(jsonPath("$[?(@.brokerCode=='BRK-01' && @.currency=='EUR')].policyCount", contains(3)))
                .andExpect(jsonPath("$[?(@.brokerCode=='BRK-01' && @.currency=='EUR')].totalFinalPremium", contains(175.00)))
                // broker2 has ACTIVE EUR: 200 (1 policy)
                .andExpect(jsonPath("$[?(@.brokerCode=='BRK-02' && @.currency=='EUR')].policyCount", contains(1)))
                .andExpect(jsonPath("$[?(@.brokerCode=='BRK-02' && @.currency=='EUR')].totalFinalPremium", contains(200.00)));

        // status=CANCELLED => only broker1 has 1 cancelled EUR (999)
        mvc.perform(get("/getPolicyReportByBroker")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-31")
                        .param("status", "CANCELLED")
                        .param("currency", "EUR"))

                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        System.err.println("Resolved exception:");
                        result.getResolvedException().printStackTrace();
                    } else {
                        System.err.println("No resolved exception - response status: " + result.getResponse().getStatus());
                    }
                })

                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].brokerCode", is("BRK-01")))
                .andExpect(jsonPath("$[0].policyCount", is(1)))
                .andExpect(jsonPath("$[0].totalFinalPremium", is(999.00)));
    }

    @Test
    void getPolicyReportByCounty_aggregations_andFilters() throws Exception {
        seedPolicies();

        mvc.perform(get("/getPolicyReportByCounty")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-31")
                        .param("status", "ACTIVE")
                        .param("currency", "EUR"))

                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        System.err.println("Resolved exception:");
                        result.getResolvedException().printStackTrace();
                    } else {
                        System.err.println("No resolved exception - response status: " + result.getResponse().getStatus());
                    }
                })

                .andExpect(status().isOk())
                // County Cluj: Cluj-Napoca active 2 policies => 2 policies total 150
                .andExpect(jsonPath("$[?(@.countyName=='Cluj' && @.currency=='EUR')].policyCount", contains(2)))
                .andExpect(jsonPath("$[?(@.countyName=='Cluj' && @.currency=='EUR')].totalFinalPremium", contains(150.00)))
                // County Galati: 1 policy total 25
                .andExpect(jsonPath("$[?(@.countyName=='Galati' && @.currency=='EUR')].policyCount", contains(1)))
                .andExpect(jsonPath("$[?(@.countyName=='Galati' && @.currency=='EUR')].totalFinalPremium", contains(25.00)))
                // County Brasov: 1 policy total 200
                .andExpect(jsonPath("$[?(@.countyName=='Brasov' && @.currency=='EUR')].policyCount", contains(1)))
                .andExpect(jsonPath("$[?(@.countyName=='Brasov' && @.currency=='EUR')].totalFinalPremium", contains(200.00)));

        // buildingType=RESIDENTIAL => Brasov should disappear
        mvc.perform(get("/getPolicyReportByCounty")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-31")
                        .param("status", "ACTIVE")
                        .param("currency", "EUR")
                        .param("buildingType", "RESIDENTIAL"))

                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        System.err.println("Resolved exception:");
                        result.getResolvedException().printStackTrace();
                    } else {
                        System.err.println("No resolved exception - response status: " + result.getResponse().getStatus());
                    }
                })

                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].countyName", hasItems("Cluj", "Galati")));
    }

    @Test
    void getPolicyReportByCountry_aggregations_andFilters() throws Exception {
        seedPolicies();

        mvc.perform(get("/getPolicyReportByCountry")
                        .param("from", "2026-01-01")
                        .param("to", "2026-01-31")
                        .param("status", "ACTIVE")
                        .param("currency", "EUR"))

                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        System.err.println("Resolved exception:");
                        result.getResolvedException().printStackTrace();
                    } else {
                        System.err.println("No resolved exception - response status: " + result.getResponse().getStatus());
                    }
                })

                .andExpect(status().isOk())
                // Romania: all active EUR policies (Cluj 150 + Galati 25 + Brasov 200 = 375)
                .andExpect(jsonPath("$[?(@.countryName=='Romania' && @.currency=='EUR')].policyCount", contains(4)))
                .andExpect(jsonPath("$[?(@.countryName=='Romania' && @.currency=='EUR')].totalFinalPremium", contains(375.00)));

        // date filter: only 2026-01-10..2026-01-15 => P-001 (100) + P-005 (25) => 2 policies total 125
        mvc.perform(get("/getPolicyReportByCountry")
                        .param("from", "2026-01-10")
                        .param("to", "2026-01-15")
                        .param("status", "ACTIVE")
                        .param("currency", "EUR"))

                .andDo(result -> {
                    if (result.getResolvedException() != null) {
                        System.err.println("Resolved exception:");
                        result.getResolvedException().printStackTrace();
                    } else {
                        System.err.println("No resolved exception - response status: " + result.getResponse().getStatus());
                    }
                })

                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].countryName", is("Romania")))
                .andExpect(jsonPath("$[0].policyCount", is(2)))
                .andExpect(jsonPath("$[0].totalFinalPremium", is(125.00)));
    }

    // SECURITY sanity test
    @Test
    @WithMockUser(roles = "BROKER")
    void forbidden_whenNotAdmin() throws Exception {
        mvc.perform(get("/getPolicyReportByCountry"))
                .andExpect(status().isForbidden());
    }
}