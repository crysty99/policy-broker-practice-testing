package learning.assignment_insurance.service.policy;

import jakarta.persistence.EntityNotFoundException;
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
import learning.assignment_insurance.util.SearchUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository policyRepository;
    private final ClientRepository clientRepository;
    private final BuildingRepository buildingRepository;
    private final CurrencyRepository currencyRepository;
    private final BrokerService brokerService;
    private final PremiumCalculationService premiumCalculationService;

    @Autowired
    public PolicyServiceImpl(PolicyRepository policyRepository, ClientRepository clientRepository, BuildingRepository buildingRepository, CurrencyRepository currencyRepository, BrokerService brokerService, PremiumCalculationService premiumCalculationService) {
        this.policyRepository = policyRepository;
        this.clientRepository = clientRepository;
        this.buildingRepository = buildingRepository;
        this.currencyRepository = currencyRepository;
        this.brokerService = brokerService;
        this.premiumCalculationService = premiumCalculationService;
    }

    @Override
    @Transactional
    public PolicyViewDTO createDraft(PolicyCreateDraftDTO dto, Long currentBrokerId) {
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found: " + dto.getClientId()));

        Building building = buildingRepository.findById(dto.getBuildingId())
                .orElseThrow(() -> new EntityNotFoundException("Building not found: " + dto.getBuildingId()));

        Currency currency = currencyRepository.findById(dto.getCurrencyId())
                .orElseThrow(() -> new EntityNotFoundException("Currency not found: " + dto.getCurrencyId()));

        User broker = brokerService.getBroker(currentBrokerId);

        assertValidBroker(broker, null);

        if (building.getOwner() == null || building.getOwner().getId() == null ||
                !building.getOwner().getId().equals(client.getId())) {
            throw new IllegalArgumentException("Building is not owned by the selected client.");
        }

        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new IllegalArgumentException("startDate must be <= endDate");
        }

        Policy policy = new Policy();
        policy.setPolicyNumber(generatePolicyNumber());
        policy.setClient(client);
        policy.setBuilding(building);
        policy.setBroker(broker);
        policy.setCurrency(currency);
        policy.setStatus(PolicyStatus.DRAFT);
        policy.setStartDate(dto.getStartDate());
        policy.setEndDate(dto.getEndDate());
        policy.setBasePremium(dto.getBasePremium());

        policy.setBrokerCommissionPercentage(broker.getBrokerCommissionPercentage());

        // asOfDate = today
        premiumCalculationService.recalculatePolicyPremium(policy, LocalDate.now());

        Policy saved = policyRepository.save(policy);
        return mapToView(saved);
    }

    private static void assertValidBroker(User broker, Policy policy) {
        if (broker.getBrokerStatus() != BrokerStatus.ACTIVE) {
            throw new IllegalStateException("Broker is inactive and cannot create policies.");
        }

        if (policy != null && !policy.getBroker().getId().equals(broker.getId())) {
            throw new SecurityException("Only the broker who created the policy can modify it.");
        }
    }

    @Override
    @Transactional
    public PolicyViewDTO activate(Long policyId, Long currentBrokerId) {
        User broker = brokerService.getBroker(currentBrokerId);

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + policyId));

        if (policy.getStatus() != PolicyStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT policies can be activated.");
        }

        if (policy.getStartDate() != null && policy.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Start date is in the past.");
        }

        assertValidBroker(broker, policy);

        premiumCalculationService.recalculatePolicyPremium(policy, LocalDate.now());

        policy.setStatus(PolicyStatus.ACTIVE);
        Policy saved = policyRepository.save(policy);
        return mapToView(saved);
    }

    @Override
    @Transactional
    public PolicyViewDTO cancel(Long policyId, PolicyCancelDTO dto, Long currentBrokerId) {
        User broker = brokerService.getBroker(currentBrokerId);

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new EntityNotFoundException("Policy not found: " + policyId));

        if (policy.getStatus() != PolicyStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE policies can be cancelled.");
        }

        assertValidBroker(broker, policy);

        policy.setStatus(PolicyStatus.CANCELLED);
        policy.setCancelledAt(LocalDateTime.now());
        policy.setCancellationReason(dto.getReason());

        Policy saved = policyRepository.save(policy);
        return mapToView(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicyViewDTO> listByClient(Long clientId, Integer page, Integer size, String sort) {
        var pageReq = new SearchUtil().getPageRequest(page, size, sort);
        return policyRepository.findByClientId(clientId, pageReq).map(this::mapToView);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicyViewDTO> listByBroker(Long brokerId, Integer page, Integer size, String sort) {
        var pageReq = new SearchUtil().getPageRequest(page, size, sort);
        return policyRepository.findByBrokerId(brokerId, pageReq).map(this::mapToView);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicyViewDTO> listByStatus(PolicyStatus status, Integer page, Integer size, String sort) {
        var pageReq = new SearchUtil().getPageRequest(page, size, sort);
        return policyRepository.findByStatus(status, pageReq).map(this::mapToView);
    }

    private String generatePolicyNumber() {
        String policyNumber = "PO-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        if (policyRepository.existsByPolicyNumber(policyNumber)) {
            return generatePolicyNumber();
        }
        return policyNumber;
    }

    @Override
    public PolicyViewDTO mapToView(Policy policy) {
        String currencyCode = policy.getCurrency() != null ? policy.getCurrency().getCode() : null;
        String clientName = policy.getClient() != null ? policy.getClient().getName() : null;
        String brokerUsername = policy.getBroker() != null ? policy.getBroker().getUsername() : null;

        Long clientId = policy.getClient() != null ? policy.getClient().getId() : null;
        Long buildingId = policy.getBuilding() != null ? policy.getBuilding().getId() : null;
        Long brokerId = policy.getBroker() != null ? policy.getBroker().getId() : null;

        return new PolicyViewDTO(
                policy.getId(),
                policy.getPolicyNumber(),
                clientId,
                clientName,
                buildingId,
                brokerId,
                brokerUsername,
                policy.getStatus(),
                policy.getStartDate(),
                policy.getEndDate(),
                policy.getBasePremium(),
                policy.getFinalPremium(),
                currencyCode
        );
    }
}
