package learning.assignment_insurance.service.user.broker;

import jakarta.persistence.criteria.Predicate;
//import learning.assignment_insurance.dto.user.broker.BrokerSearchDTO;
//import learning.assignment_insurance.dto.user.broker.BrokerViewDTO;
import learning.assignment_insurance.generated.model.BrokerSearchDTO;
import learning.assignment_insurance.generated.model.BrokerViewDTO;
import learning.assignment_insurance.generated.model.BrokerViewDTOPage;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.repository.UserRepository;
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
public class BrokerSearchServiceImpl implements SearchService<BrokerSearchDTO> {

    private final UserRepository userRepository;
    private final BrokerServiceImpl brokerService;

    @Autowired
    public BrokerSearchServiceImpl(UserRepository userRepository, BrokerServiceImpl brokerService) {
        this.userRepository = userRepository;
        this.brokerService = brokerService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BrokerViewDTO> search(BrokerSearchDTO dto, Integer page, Integer size, String sort) {
        var pageReq = new SearchUtil().getPageRequest(page, size, sort);
        return userRepository.findAll(getSpecification(dto), pageReq).map(brokerService::mapToView);
    }

    public BrokerViewDTOPage toView(Page<BrokerViewDTO> page) {
        return new BrokerViewDTOPage()
                .content(page.getContent())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .number(page.getNumber())
                .size(page.getSize());
    }

    @Override
    public Specification<User> getSpecification(BrokerSearchDTO dto) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            //filter by brokerCode not null
            predicates.add(criteriaBuilder.isNotNull(root.get("brokerCode")));

            if (dto == null) return criteriaBuilder.and(predicates.toArray(new Predicate[0]));

            if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.lower(root.get("email")), dto.getEmail().trim().toLowerCase()));
            }

            if (dto.getBrokerCode() != null && !dto.getBrokerCode().isBlank()) {
                String pattern = "%" + dto.getBrokerCode().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("brokerCode")), pattern));
            }

            if (dto.getBrokerName() != null && !dto.getBrokerName().isBlank()) {
                String pattern = "%" + dto.getBrokerName().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("brokerName")), pattern));
            }

            if (dto.getStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("brokerStatus"), dto.getStatus()));
            }

            assert query != null;
            query.distinct(true);
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
