package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
import learning.assignment_insurance.dto.policy.PolicyCancelDTO;
import learning.assignment_insurance.dto.policy.PolicyCreateDraftDTO;
import learning.assignment_insurance.dto.policy.PolicySearchDTO;
import learning.assignment_insurance.dto.policy.PolicyViewDTO;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.service.policy.PolicySearchServiceImpl;
import learning.assignment_insurance.service.policy.PolicyService;
import learning.assignment_insurance.util.PolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@PreAuthorize("hasRole('BROKER')")
public class PolicyController {

    private final PolicyService policyService;
    private final PolicySearchServiceImpl policySearchService;

    public PolicyController(PolicyService policyService, PolicySearchServiceImpl policySearchService) {
        this.policyService = policyService;
        this.policySearchService = policySearchService;
    }

    @PostMapping("/createDraftPolicy")
    public PolicyViewDTO createDraftPolicy(@Valid @RequestBody PolicyCreateDraftDTO dto,
                                           @AuthenticationPrincipal User currentUser) {
        return policyService.createDraft(dto, currentUser.getId());
    }

    @PostMapping("/activatePolicy")
    public PolicyViewDTO activatePolicy(@RequestParam("policyId") Long policyId,
                                        @AuthenticationPrincipal User currentUser) {
        return policyService.activate(policyId, currentUser.getId());
    }

    @PostMapping("/cancelPolicy")
    public PolicyViewDTO cancelPolicy(@RequestParam("policyId") Long policyId,
                                      @Valid @RequestBody PolicyCancelDTO dto,
                                      @AuthenticationPrincipal User currentUser) {
        return policyService.cancel(policyId, dto, currentUser.getId());
    }

    @GetMapping("/listPoliciesByClient")
    public Page<PolicyViewDTO> listPoliciesByClient(@RequestParam("clientId") Long clientId,
                                                    @RequestParam(defaultValue = "0") Integer page,
                                                    @RequestParam(defaultValue = "20") Integer size,
                                                    @RequestParam(defaultValue = "[]") String sort) {
        return policyService.listByClient(clientId, page, size, sort);
    }

    @GetMapping("/listMyPolicies")
    public Page<PolicyViewDTO> listMyPolicies(@AuthenticationPrincipal User currentUser,
                                              @RequestParam(defaultValue = "0") Integer page,
                                              @RequestParam(defaultValue = "20") Integer size,
                                              @RequestParam(defaultValue = "[]") String sort) {
        return policyService.listByBroker(currentUser.getId(), page, size, sort);
    }

    @GetMapping("/listPoliciesByStatus")
    public Page<PolicyViewDTO> listPoliciesByStatus(@RequestParam("status") PolicyStatus status,
                                                    @RequestParam(defaultValue = "0") Integer page,
                                                    @RequestParam(defaultValue = "20") Integer size,
                                                    @RequestParam(defaultValue = "[]") String sort) {
        return policyService.listByStatus(status, page, size, sort);
    }

    @PostMapping("/searchPolicies")
    public Page<PolicyViewDTO> searchPolicies(@Valid @RequestBody(required = false) PolicySearchDTO dto,
                                              @RequestParam(defaultValue = "0") Integer page,
                                              @RequestParam(defaultValue = "20") Integer size,
                                              @RequestParam(defaultValue = "[]") String sort) {
        return policySearchService.search(dto, page, size, sort);
    }
}
