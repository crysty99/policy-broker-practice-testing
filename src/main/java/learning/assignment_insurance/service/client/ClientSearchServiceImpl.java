package learning.assignment_insurance.service.client;


import jakarta.persistence.criteria.Predicate;
//import learning.assignment_insurance.dto.client.ClientSearchDTO;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.repository.ClientRepository;
import learning.assignment_insurance.service.SearchService;
import learning.assignment_insurance.util.SearchUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClientSearchServiceImpl implements SearchService<ClientSearchDTO> {

    private final ClientRepository clientRepository;
    private final ClientService clientService;

    @Autowired
    public ClientSearchServiceImpl(ClientRepository clientRepository, ClientService clientService) {
        this.clientRepository = clientRepository;
        this.clientService = clientService;
    }

    @Override
    public Page<ClientViewDTO> search(ClientSearchDTO searchDTO, Integer page, Integer size, String sort) {
        var pageReq = new SearchUtil().getPageRequest(page, size, sort);
        return clientRepository.findAll(getSpecification(searchDTO), pageReq).map(clientService::mapToView);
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

    public ClientViewDTOPage toView(Page<ClientViewDTO> page) {
        return new ClientViewDTOPage()
                .content(page.getContent())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .number(page.getNumber())
                .size(page.getSize());
    }
}