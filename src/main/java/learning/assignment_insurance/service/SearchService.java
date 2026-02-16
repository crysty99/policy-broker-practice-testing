package learning.assignment_insurance.service;

import learning.assignment_insurance.generated.model.BrokerViewDTO;
import learning.assignment_insurance.generated.model.BrokerViewDTOPage;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;

/**
 * @param <T> type of filter class
 */
public interface SearchService<T> {

    Page<?> search(T searchDTO, Integer page, Integer size, String sort);
    Specification<?> getSpecification(T searchDTO);
}
