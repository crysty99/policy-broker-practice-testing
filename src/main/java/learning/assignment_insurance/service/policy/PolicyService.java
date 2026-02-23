package learning.assignment_insurance.service.policy;

import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.model.entity.Policy;
import org.springframework.data.domain.Page;

public interface PolicyService {

    PolicyViewDTO createDraft(PolicyCreateDraftDTO dto, Long currentBrokerId);

    PolicyViewDTO activate(Long policyId, Long currentBrokerId);

    PolicyViewDTO cancel(Long policyId, PolicyCancelDTO dto, Long currentBrokerId);

    Page<PolicyViewDTO> listByClient(Long clientId, Integer page, Integer size, String sort);

    Page<PolicyViewDTO> listByBroker(Long brokerId, Integer page, Integer size, String sort);

    Page<PolicyViewDTO> listByStatus(PolicyStatus status, Integer page, Integer size, String sort);

    PolicyViewDTO mapToView(Policy policy);
}
