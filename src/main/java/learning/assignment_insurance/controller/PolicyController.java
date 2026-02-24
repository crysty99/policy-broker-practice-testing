package learning.assignment_insurance.controller;

import learning.assignment_insurance.generated.api.PolicyManagementApi;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.service.policy.PolicySearchServiceImpl;
import learning.assignment_insurance.service.policy.PolicyService;
import learning.assignment_insurance.service.user.broker.BrokerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@PreAuthorize("hasRole('BROKER')")
public class PolicyController implements PolicyManagementApi {

    private final PolicyService policyService;
    private final PolicySearchServiceImpl policySearchService;
    private final BrokerService brokerService;

    public PolicyController(PolicyService policyService, PolicySearchServiceImpl policySearchService, BrokerService brokerService) {
        this.policyService = policyService;
        this.policySearchService = policySearchService;
        this.brokerService = brokerService;
    }

    @Override
    public ResponseEntity<PolicyViewDTO> createDraftPolicy(PolicyCreateDraftDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(policyService.createDraft(dto, currentUserId()));
    }

    @Override
    public ResponseEntity<PolicyViewDTO> activatePolicy(Long policyId) {
        return ResponseEntity.ok(policyService.activate(policyId, currentUserId()));
    }

    @Override
    public ResponseEntity<PolicyViewDTO> cancelPolicy(Long policyId,
                                                      PolicyCancelDTO dto) {
        return ResponseEntity.ok(policyService.cancel(policyId, dto, currentUserId()));
    }

    @Override
    public ResponseEntity<PolicyViewDTOPage> listPoliciesByClient(Long clientId,
                                                                  Integer page,
                                                                  Integer size,
                                                                  String sort) {
        return ResponseEntity.ok(policySearchService.toView(
                policyService.listByClient(clientId, page, size, sort)));
    }

    @Override
    public ResponseEntity<PolicyViewDTOPage> listMyPolicies(Integer page,
                                                            Integer size,
                                                            String sort) {
        return ResponseEntity.ok(policySearchService.toView(
                policyService.listByBroker(currentUserId(), page, size, sort)));
    }

    @Override
    public ResponseEntity<PolicyViewDTOPage> listPoliciesByStatus(PolicyStatus status,
                                                                  Integer page,
                                                                  Integer size,
                                                                  String sort) {
        return ResponseEntity.ok(policySearchService.toView(
                policyService.listByStatus(status, page, size, sort)));
    }

    @Override
    public ResponseEntity<PolicyViewDTOPage> searchPolicies(Integer page,
                                                            Integer size,
                                                            String sort,
                                                            PolicySearchDTO dto) {
        return ResponseEntity.ok(policySearchService.toView(
                policySearchService.search(dto, page, size, sort)));
    }

    private Long currentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = auth.getPrincipal();

        if (principal instanceof User u) return u.getId();

        if (principal instanceof org.springframework.security.core.userdetails.UserDetails ud) {
            return brokerService.getBrokerByUsername(ud.getUsername()).getId();
        }

        throw new IllegalStateException("Unsupported principal: " + principal);
    }
}
