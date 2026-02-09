package learning.assignment_insurance.service.policy;

import learning.assignment_insurance.dto.policy.PolicyCancelDTO;
import learning.assignment_insurance.dto.policy.PolicyCreateDraftDTO;
import learning.assignment_insurance.dto.policy.PolicyViewDTO;
import learning.assignment_insurance.generated.model.BrokerStatus;
import learning.assignment_insurance.model.entity.*;
import learning.assignment_insurance.model.entity.metadata.Currency;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.repository.*;
import learning.assignment_insurance.service.policy.premium.PremiumCalculationService;
import learning.assignment_insurance.service.user.broker.BrokerService;
//import learning.assignment_insurance.util.BrokerStatus;
import learning.assignment_insurance.util.PolicyStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceImplTest {

    @Mock private PolicyRepository policyRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private BuildingRepository buildingRepository;
    @Mock private CurrencyRepository currencyRepository;
    @Mock private BrokerService brokerService;
    @Mock private PremiumCalculationService premiumCalculationService;

    @InjectMocks
    private PolicyServiceImpl policyService;

    private User activeBroker;
    private Client client;
    private Building building;
    private Currency currency;

    @BeforeEach
    void setup() {
        activeBroker = new User();
        activeBroker.setId(1L);
        activeBroker.setUsername("broker1");
        activeBroker.setBrokerStatus(BrokerStatus.ACTIVE);
        activeBroker.setBrokerCommissionPercentage(new BigDecimal("0.10"));

        client = new Client();
        client.setId(10L);
        client.setName("Client");

        building = new Building();
        building.setId(20L);
        building.setOwner(client);

        currency = new Currency();
        currency.setId(30L);
        currency.setCode("RON");
    }

    @Test
    void createDraft_happyPath_setsSnapshotAndCallsRecalcAndSaves() {
        PolicyCreateDraftDTO dto = new PolicyCreateDraftDTO();
        dto.setClientId(10L);
        dto.setBuildingId(20L);
        dto.setCurrencyId(30L);
        dto.setStartDate(LocalDate.now().plusDays(1));
        dto.setEndDate(LocalDate.now().plusDays(10));
        dto.setBasePremium(new BigDecimal("100.00"));

        when(clientRepository.findById(10L)).thenReturn(Optional.of(client));
        when(buildingRepository.findById(20L)).thenReturn(Optional.of(building));
        when(currencyRepository.findById(30L)).thenReturn(Optional.of(currency));
        when(brokerService.getBroker(1L)).thenReturn(activeBroker);

        // save returns the same instance
        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> inv.getArgument(0));

        PolicyViewDTO result = policyService.createDraft(dto, 1L);

        verify(premiumCalculationService).recalculatePolicyPremium(any(Policy.class), any(LocalDate.class));

        // capture saved policy
        ArgumentCaptor<Policy> captor = ArgumentCaptor.forClass(Policy.class);
        verify(policyRepository).save(captor.capture());

        Policy saved = captor.getValue();
        assertEquals(PolicyStatus.DRAFT, saved.getStatus());
        assertEquals(client, saved.getClient());
        assertEquals(building, saved.getBuilding());
        assertEquals(activeBroker, saved.getBroker());
        assertEquals(currency, saved.getCurrency());
        assertEquals(new BigDecimal("100.00"), saved.getBasePremium());

        assertEquals(new BigDecimal("0.10"), saved.getBrokerCommissionPercentage());

        assertEquals(saved.getPolicyNumber(), result.getPolicyNumber());
        assertEquals("RON", result.getCurrencyCode());
        assertEquals("Client", result.getClientName());
    }

    @Test
    void createDraft_buildingNotOwnedByClient_throws() {
        Client other = new Client(); other.setId(999L);
        building.setOwner(other);

        PolicyCreateDraftDTO dto = new PolicyCreateDraftDTO();
        dto.setClientId(10L);
        dto.setBuildingId(20L);
        dto.setCurrencyId(30L);
        dto.setStartDate(LocalDate.now().plusDays(1));
        dto.setEndDate(LocalDate.now().plusDays(2));
        dto.setBasePremium(new BigDecimal("100.00"));

        when(clientRepository.findById(10L)).thenReturn(Optional.of(client));
        when(buildingRepository.findById(20L)).thenReturn(Optional.of(building));
        when(currencyRepository.findById(30L)).thenReturn(Optional.of(currency));
        when(brokerService.getBroker(1L)).thenReturn(activeBroker);

        assertThrows(IllegalArgumentException.class, () -> policyService.createDraft(dto, 1L));
        verify(policyRepository, never()).save(any());
    }

    @Test
    void activate_happyPath_changesStatusAndRecalculates() {
        Policy policy = new Policy();
        policy.setId(100L);
        policy.setStatus(PolicyStatus.DRAFT);
        policy.setStartDate(LocalDate.now().plusDays(1));
        policy.setEndDate(LocalDate.now().plusDays(10));
        policy.setBroker(activeBroker);
        policy.setBuilding(building);
        policy.setBasePremium(new BigDecimal("100.00"));
        policy.setCurrency(currency);
        policy.setClient(client);

        when(brokerService.getBroker(1L)).thenReturn(activeBroker);
        when(policyRepository.findById(100L)).thenReturn(Optional.of(policy));
        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> inv.getArgument(0));

        PolicyViewDTO result = policyService.activate(100L, 1L);

        assertEquals(PolicyStatus.ACTIVE, policy.getStatus());
        verify(premiumCalculationService).recalculatePolicyPremium(policy, LocalDate.now());
        verify(policyRepository).save(policy);
        assertEquals(PolicyStatus.ACTIVE, result.getStatus());
    }

    @Test
    void activate_startDateInPast_throws() {
        Policy policy = new Policy();
        policy.setId(100L);
        policy.setStatus(PolicyStatus.DRAFT);
        policy.setStartDate(LocalDate.now().minusDays(1));
        policy.setBroker(activeBroker);

        when(brokerService.getBroker(1L)).thenReturn(activeBroker);
        when(policyRepository.findById(100L)).thenReturn(Optional.of(policy));

        assertThrows(IllegalArgumentException.class, () -> policyService.activate(100L, 1L));
        verify(policyRepository, never()).save(any());
    }

    @Test
    void cancel_onlyActiveAllowed_setsCancelledFields() {
        Policy policy = new Policy();
        policy.setId(200L);
        policy.setStatus(PolicyStatus.ACTIVE);
        policy.setBroker(activeBroker);

        when(brokerService.getBroker(1L)).thenReturn(activeBroker);
        when(policyRepository.findById(200L)).thenReturn(Optional.of(policy));
        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> inv.getArgument(0));

        PolicyCancelDTO cancelDTO = new PolicyCancelDTO();
        cancelDTO.setReason("Client request");

        PolicyViewDTO result = policyService.cancel(200L, cancelDTO, 1L);

        assertEquals(PolicyStatus.CANCELLED, policy.getStatus());
        assertNotNull(policy.getCancelledAt());
        assertEquals("Client request", policy.getCancellationReason());
        verify(policyRepository).save(policy);
        assertEquals(PolicyStatus.CANCELLED, result.getStatus());
    }

    @Test
    void cancel_notActive_throws() {
        Policy policy = new Policy();
        policy.setId(200L);
        policy.setStatus(PolicyStatus.DRAFT);
        policy.setBroker(activeBroker);

        when(brokerService.getBroker(1L)).thenReturn(activeBroker);
        when(policyRepository.findById(200L)).thenReturn(Optional.of(policy));

        assertThrows(IllegalStateException.class, () -> policyService.cancel(200L, new PolicyCancelDTO(), 1L));
        verify(policyRepository, never()).save(any());
    }

    @Test
    void activate_onlyCreatorBrokerCanModify_throwsSecurity() {
        User otherBroker = new User();
        otherBroker.setId(999L);
        otherBroker.setBrokerStatus(BrokerStatus.ACTIVE);

        Policy policy = new Policy();
        policy.setId(100L);
        policy.setStatus(PolicyStatus.DRAFT);
        policy.setStartDate(LocalDate.now().plusDays(1));
        policy.setBroker(otherBroker);

        when(brokerService.getBroker(1L)).thenReturn(activeBroker);
        when(policyRepository.findById(100L)).thenReturn(Optional.of(policy));

        assertThrows(SecurityException.class, () -> policyService.activate(100L, 1L));
        verify(policyRepository, never()).save(any());
    }

    @Test
    void createDraft_inactiveBroker_throws() {
        activeBroker.setBrokerStatus(BrokerStatus.INACTIVE);

        PolicyCreateDraftDTO dto = new PolicyCreateDraftDTO();
        dto.setClientId(10L);
        dto.setBuildingId(20L);
        dto.setCurrencyId(30L);
        dto.setStartDate(LocalDate.now().plusDays(1));
        dto.setEndDate(LocalDate.now().plusDays(10));
        dto.setBasePremium(new BigDecimal("100.00"));

        when(clientRepository.findById(10L)).thenReturn(Optional.of(client));
        when(buildingRepository.findById(20L)).thenReturn(Optional.of(building));
        when(currencyRepository.findById(30L)).thenReturn(Optional.of(currency));
        when(brokerService.getBroker(1L)).thenReturn(activeBroker);

        assertThrows(IllegalStateException.class, () -> policyService.createDraft(dto, 1L));
        verify(policyRepository, never()).save(any());
    }
}
