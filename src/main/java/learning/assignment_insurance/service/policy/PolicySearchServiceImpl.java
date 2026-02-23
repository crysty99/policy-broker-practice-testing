package learning.assignment_insurance.service.policy;

import jakarta.persistence.criteria.Predicate;
import learning.assignment_insurance.generated.model.PolicySearchDTO;
import learning.assignment_insurance.generated.model.PolicyViewDTO;
import learning.assignment_insurance.generated.model.PolicyViewDTOPage;
import learning.assignment_insurance.model.entity.Policy;
import learning.assignment_insurance.repository.PolicyRepository;
import learning.assignment_insurance.service.SearchService;
import learning.assignment_insurance.util.SearchUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PolicySearchServiceImpl implements SearchService<PolicySearchDTO> {

    private final PolicyRepository policyRepository;
    private final PolicyService policyService;

    @Autowired
    public PolicySearchServiceImpl(PolicyRepository policyRepository, PolicyService policyService) {
        this.policyRepository = policyRepository;
        this.policyService = policyService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicyViewDTO> search(PolicySearchDTO dto, Integer page, Integer size, String sort) {
        var pageReq = new SearchUtil().getPageRequest(page, size, sort);

        return policyRepository.findAll(getSpecification(dto), pageReq).map(policyService::mapToView);
    }

    @Override
    public Specification<Policy> getSpecification(PolicySearchDTO dto) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (dto == null) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }

            if (dto.getClientId() != null) {
                predicates.add(cb.equal(root.get("client").get("id"), dto.getClientId()));
            }
            if (dto.getBrokerId() != null) {
                predicates.add(cb.equal(root.get("broker").get("id"), dto.getBrokerId()));
            }
            if (dto.getBuildingId() != null) {
                predicates.add(cb.equal(root.get("building").get("id"), dto.getBuildingId()));
            }
            if (dto.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), dto.getStatus()));
            }

            if (dto.getPolicyNumber() != null && !dto.getPolicyNumber().isBlank()) {
                predicates.add(cb.equal(root.get("policyNumber"), dto.getPolicyNumber().trim()));
            }

            if (dto.getStartFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), dto.getStartFrom()));
            }
            if (dto.getStartTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("startDate"), dto.getStartTo()));
            }

            if (dto.getEndFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("endDate"), dto.getEndFrom()));
            }
            if (dto.getEndTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("endDate"), dto.getEndTo()));
            }

            assert query != null;
            query.distinct(true);

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public PolicyViewDTOPage toView(Page<PolicyViewDTO> page) {
        return new PolicyViewDTOPage()
                .content(page.getContent())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .number(page.getNumber())
                .size(page.getSize());
    }
}
