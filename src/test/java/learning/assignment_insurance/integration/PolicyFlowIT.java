package learning.assignment_insurance.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.model.entity.Policy;
import learning.assignment_insurance.repository.PolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class PolicyFlowIT {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Autowired
    EntityManager em;
    @Autowired
    PolicyRepository policyRepository;
    @Autowired
    DbCleanup dbCleanup;

    private PolicyFlowSeedFactory.Ctx ctx;

    @BeforeEach
    void setup() {
        dbCleanup.truncateAll();
        ctx = PolicyFlowSeedFactory.seed(em);
        em.flush();
        em.clear();
    }

    @Test
    @WithMockUser(username = "broker1", roles = "BROKER")
    void fullFlow_createClient_building_draft_activate_persistedLinksAndFinalPremium() throws Exception {

        // 1) createClient
        ClientCreateDTO clientCreate = new ClientCreateDTO()
                .identificationNumber("1234567890123")
                .type(ClientType.INDIVIDUAL)
                .name("Client IT");

        String clientResp = mockMvc.perform(post("/createClient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientCreate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andReturn().getResponse().getContentAsString();

        long clientId = objectMapper.readTree(clientResp).get("id").asLong();

        // 2) createBuilding
        RiskIndicators risk = new RiskIndicators()
                .floodZone(false)
                .earthquakeZone(false);

        BuildingCreateDTO buildingCreate = new BuildingCreateDTO()
                .cityId(ctx.city.getId())
                .constructionYear(2000)
                .buildingType(BuildingType.RESIDENTIAL)
                .numberOfFloors(2)
                .surfaceArea(120.0)
                .insuredValue(new BigDecimal("250000.00"))
                .riskIndicators(risk);

        String buildingResp = mockMvc.perform(post("/createBuilding")
                        .queryParam("clientId", String.valueOf(clientId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildingCreate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andReturn().getResponse().getContentAsString();

        long buildingId = objectMapper.readTree(buildingResp).get("id").asLong();

        // 3) createDraftPolicy
        LocalDate start = LocalDate.now().plusDays(1);
        LocalDate end = start.plusDays(10);

        BigDecimal basePremium = new BigDecimal("100.00");

        PolicyCreateDraftDTO draft = new PolicyCreateDraftDTO()
                .clientId(clientId)
                .buildingId(buildingId)
                .currencyId(ctx.currencyRon.getId())
                .basePremium(basePremium)
                .startDate(start)
                .endDate(end);

        String policyResp = mockMvc.perform(post("/createDraftPolicy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(draft)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.clientId", is((int) clientId)))
                .andExpect(jsonPath("$.buildingId", is((int) buildingId)))
                .andExpect(jsonPath("$.basePremium", is(100.00)))
                .andExpect(jsonPath("$.finalPremium", notNullValue()))
                .andReturn().getResponse().getContentAsString();

        long policyId = objectMapper.readTree(policyResp).get("id").asLong();

        // 4) activatePolicy
        mockMvc.perform(patch("/activatePolicy")
                        .queryParam("policyId", String.valueOf(policyId))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is((int) policyId)));

        // 5) DB asserts (persisted + links + final premium)
        em.flush();
        em.clear();

        Policy persisted = policyRepository.findById(policyId)
                .orElseThrow(() -> new AssertionError("Policy not persisted"));

        // Links
        assertEquals(clientId, persisted.getClient().getId());
        assertEquals(buildingId, persisted.getBuilding().getId());
        assertNotNull(persisted.getBroker(), "broker must be set");
        assertEquals("broker1", persisted.getBroker().getUsername());

        // Final premium correctness:
        assertNotNull(persisted.getFinalPremium(), "finalPremium must be computed");
        assertTrue(persisted.getFinalPremium().compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    @WithMockUser(username = "broker1", roles = "BROKER")
    void invalidPolicyCreation_nonExistentIds_and_negativePremium_returnsErrors_andDoesNotPersist() throws Exception {

        long beforeCount = policyRepository.count();

        // 1) non-existent client/building -> returns 404 NOT_FOUND
        PolicyCreateDraftDTO nonExistentRefs = new PolicyCreateDraftDTO()
                .clientId(999999L)
                .buildingId(888888L)
                .currencyId(ctx.currencyRon.getId())
                .basePremium(new BigDecimal("100.00"))
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(10));

        String respA = mockMvc.perform(post("/createDraftPolicy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nonExistentRefs)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        ErrorResponse errA = objectMapper.readValue(respA, ErrorResponse.class);
        assertEquals("NOT_FOUND", errA.getCode());
        assertNotNull(errA.getMessage());
        assertEquals("/createDraftPolicy", errA.getPath());


        // 2) negative premium -> use existing client/building

        long clientId = createClientAndGetId("ID-NEG-0001", "Client Negative Premium");
        long buildingId = createBuildingAndGetId(clientId, ctx.city.getId());

        PolicyCreateDraftDTO negativePremium = new PolicyCreateDraftDTO()
                .clientId(clientId)
                .buildingId(buildingId)
                .currencyId(ctx.currencyRon.getId())
                .basePremium(new BigDecimal("-1.00"))
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(10));

        String respB = mockMvc.perform(post("/createDraftPolicy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(negativePremium)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        ErrorResponse errB = objectMapper.readValue(respB, ErrorResponse.class);
        assertEquals("VALIDATION_FAILED", errB.getCode());
        assertNotNull(errB.getMessage());
        assertEquals("/createDraftPolicy", errB.getPath());

        long afterCount = policyRepository.count();
        assertEquals(beforeCount, afterCount, "No policy should be created on invalid requests");
    }



    @Test
    void brokerDeactivationBehaviour_adminDeactivatesBroker_thenBrokerCannotCreateNewPolicy_existingPoliciesUnaffected() throws Exception {

        // ---------- Step A: broker2 creates a full draft policy (while active) ----------
        long clientId;
        long buildingId;
        long existingPolicyId;

        {
            // switch security context: broker2
            // (in JUnit, easiest is to just do the calls in blocks with separate @WithMockUser tests,
            // but here we keep it in one test using SecurityMockMvcRequestPostProcessors.user)
        }

        // We'll use requestPostProcessor to simulate different users inside one test.
        var broker2 = org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("broker2").roles("BROKER");
        var admin = org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("admin").roles("ADMIN");

        // createClient as broker2
        ClientCreateDTO clientCreate = new ClientCreateDTO()
                .identificationNumber("ID-B2-0001")
                .type(ClientType.INDIVIDUAL)
                .name("Client Broker2");

        String clientResp = mockMvc.perform(post("/createClient")
                        .with(broker2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientCreate)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        clientId = objectMapper.readTree(clientResp).get("id").asLong();

        // createBuilding as broker2
        RiskIndicators risk = new RiskIndicators()
                .floodZone(false)
                .earthquakeZone(false);

        BuildingCreateDTO buildingCreate = new BuildingCreateDTO()
                .cityId(ctx.city.getId())
                .constructionYear(2010)
                .buildingType(BuildingType.RESIDENTIAL)
                .numberOfFloors(1)
                .surfaceArea(80.0)
                .insuredValue(new BigDecimal("150000.00"))
                .riskIndicators(risk);

        String buildingResp = mockMvc.perform(post("/createBuilding")
                        .with(broker2)
                        .queryParam("clientId", String.valueOf(clientId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildingCreate)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        buildingId = objectMapper.readTree(buildingResp).get("id").asLong();

        // createDraftPolicy as broker2
        PolicyCreateDraftDTO draft1 = new PolicyCreateDraftDTO()
                .clientId(clientId)
                .buildingId(buildingId)
                .currencyId(ctx.currencyRon.getId())
                .basePremium(new BigDecimal("100.00"))
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(10));

        String policyResp1 = mockMvc.perform(post("/createDraftPolicy")
                        .with(broker2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(draft1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andReturn().getResponse().getContentAsString();

        existingPolicyId = objectMapper.readTree(policyResp1).get("id").asLong();

        // sanity DB check: policy exists and broker is broker2
        em.flush();
        em.clear();

        Policy existing = policyRepository.findById(existingPolicyId)
                .orElseThrow(() -> new AssertionError("Existing policy not persisted"));
        assertEquals("broker2", existing.getBroker().getUsername());

        long beforeCount = policyRepository.count();

        // ---------- Step B: ADMIN deactivates broker2 via /setBrokerActive ----------
        mockMvc.perform(patch("/setBrokerActive")
                        .with(admin)
                        .queryParam("id", String.valueOf(ctx.broker2ToDeactivate.getId()))
                        .queryParam("active", "false")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(ctx.broker2ToDeactivate.getId().intValue())));

        // ---------- Step C: broker2 tries to create another policy -> must be rejected ----------
        PolicyCreateDraftDTO draft2 = new PolicyCreateDraftDTO()
                .clientId(clientId)
                .buildingId(buildingId)
                .currencyId(ctx.currencyRon.getId())
                .basePremium(new BigDecimal("120.00"))
                .startDate(LocalDate.now().plusDays(2))
                .endDate(LocalDate.now().plusDays(12));

        String errBody = mockMvc.perform(post("/createDraftPolicy")
                        .with(broker2)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(draft2)))
                .andExpect(status().is4xxClientError()) // 400 or 403, depinde de implementare
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        // Assert ErrorResponse fields (no "generic json")
        ErrorResponse err = objectMapper.readValue(errBody, ErrorResponse.class);
        assertNotNull(err.getCode());
        assertNotNull(err.getMessage());
        assertEquals("/createDraftPolicy", err.getPath());

        // ---------- Step D: existing policies remain unaffected ----------
        em.flush();
        em.clear();

        Policy stillThere = policyRepository.findById(existingPolicyId)
                .orElseThrow(() -> new AssertionError("Existing policy disappeared after broker deactivation"));
        assertEquals("broker2", stillThere.getBroker().getUsername());

        long afterCount = policyRepository.count();
        assertEquals(beforeCount, afterCount, "No new policy should be created by deactivated broker");
    }

    // --- helpers

    private long createClientAndGetId(String identificationNumber, String name) throws Exception {
        ClientCreateDTO dto = new ClientCreateDTO()
                .identificationNumber(identificationNumber)
                .type(ClientType.INDIVIDUAL)
                .name(name);

        String resp = mockMvc.perform(post("/createClient")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(resp).get("id").asLong();
    }

    private long createBuildingAndGetId(long clientId, long cityId) throws Exception {
        // folosește clasa ta OpenAPI RiskIndicators (Boolean fields)
        RiskIndicators risk = new RiskIndicators()
                .floodZone(false)
                .earthquakeZone(false);

        BuildingCreateDTO dto = new BuildingCreateDTO()
                .cityId(cityId)
                .constructionYear(2000)
                .buildingType(BuildingType.RESIDENTIAL)
                .numberOfFloors(1)
                .surfaceArea(80.0)
                .insuredValue(new BigDecimal("150000.00"))
                .riskIndicators(risk);

        String resp = mockMvc.perform(post("/createBuilding")
                        .queryParam("clientId", String.valueOf(clientId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(resp).get("id").asLong();
    }
}
