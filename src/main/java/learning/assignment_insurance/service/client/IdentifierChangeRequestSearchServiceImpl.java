package learning.assignment_insurance.service.client;

import jakarta.persistence.criteria.Predicate;
import learning.assignment_insurance.dto.client.IdentifierChangeRequestSearchDTO;
import learning.assignment_insurance.model.entity.IdentifierChangeRequest;
import learning.assignment_insurance.repository.IdentifierChangeRequestRepository;
import learning.assignment_insurance.service.SearchService;
import learning.assignment_insurance.util.SearchUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class IdentifierChangeRequestSearchServiceImpl implements SearchService<IdentifierChangeRequestSearchDTO> {

    private final IdentifierChangeRequestRepository repo;

    @Autowired
    public IdentifierChangeRequestSearchServiceImpl(IdentifierChangeRequestRepository repo) {
        this.repo = repo;
    }

    @Override
    public Page<IdentifierChangeRequest> search(
            IdentifierChangeRequestSearchDTO dto,
            Integer page,
            Integer size,
            String sort
    ) {
        return repo.findAll(getSpecification(dto), new SearchUtil().getPageRequest(page, size, sort));
    }

    @Override
    public Specification<IdentifierChangeRequest> getSpecification(IdentifierChangeRequestSearchDTO dto) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (dto == null) {
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }

            if (dto.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), dto.getStatus()));
            }

            if (dto.getClientId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("client").get("id"), dto.getClientId()));
            }

            if (dto.getRequestedBy() != null) {
                predicates.add(criteriaBuilder.equal(root.get("requestedBy"), dto.getRequestedBy()));
            }

            if (dto.getReviewedBy() != null) {
                predicates.add(criteriaBuilder.equal(root.get("reviewedBy"), dto.getReviewedBy()));
            }

            if (dto.getRequestedType() != null) {
                predicates.add(criteriaBuilder.equal(root.get("requestedType"), dto.getRequestedType()));
            }

            if (dto.getRequestedIdentifier() != null) {
//                String pattern = "%" + dto.getRequestedIdentifier().trim() + "%";
//                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("requestedIdentifier")), pattern.toLowerCase()));
                predicates.add(criteriaBuilder.equal(root.get("requestedIdentifier"), dto.getRequestedIdentifier()));
            }

            if (dto.getRequestedAtFrom() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("requestedAt"), dto.getRequestedAtFrom()));
            }

            if (dto.getRequestedAtTo() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("requestedAt"), dto.getRequestedAtTo()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
