package learning.assignment_insurance.service.client;


import jakarta.persistence.criteria.Predicate;
import learning.assignment_insurance.dto.client.ClientSearchDTO;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.repository.ClientRepository;
import learning.assignment_insurance.service.SearchService;
import learning.assignment_insurance.util.SearchUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClientSearchServiceImpl implements SearchService<ClientSearchDTO> {

    private final ClientRepository clientRepository;

    @Autowired
    public ClientSearchServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    public Page<Client> search(ClientSearchDTO searchDTO, Integer page, Integer size, String sort) {
        return clientRepository.findAll(getSpecification(searchDTO), new SearchUtil().getPageRequest(page, size, sort));
    }

    @Override
    public Specification<Client> getSpecification(ClientSearchDTO searchDTO) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (searchDTO == null) {
                return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
            }

            if (searchDTO.getName() != null && !searchDTO.getName().isBlank()) {
                String pattern = "%" + searchDTO.getName().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), pattern));
            }

            if (searchDTO.getIdentificationNumber() != null && !searchDTO.getIdentificationNumber().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("identificationNumber"), searchDTO.getIdentificationNumber().trim()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}