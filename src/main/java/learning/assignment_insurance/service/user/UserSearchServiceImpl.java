package learning.assignment_insurance.service.user;

import jakarta.persistence.criteria.Predicate;
import learning.assignment_insurance.dto.user.UserSearchDTO;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.repository.UserRepository;
import learning.assignment_insurance.service.SearchService;
import learning.assignment_insurance.util.SearchUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Deprecated
@Service
public class UserSearchServiceImpl extends UserServiceImpl implements SearchService<UserSearchDTO> {

    private final UserRepository userRepository;

    @Autowired
    public UserSearchServiceImpl(UserRepository userRepository) {
        super(userRepository);
        this.userRepository = userRepository;
    }

    public Page<User> search(UserSearchDTO userSearchDTO, Integer page, Integer size, String sort) {
        return userRepository.findAll(getSpecification(userSearchDTO), new SearchUtil().getPageRequest(page, size, sort));
    }

    public Specification<User> getSpecification(UserSearchDTO userSearchDTO) {
        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (userSearchDTO.getEmail() != null) {
                predicates.add(criteriaBuilder.equal(root.get("email"),userSearchDTO.getEmail()));
            }

            if (userSearchDTO.getUsername() != null) {
                predicates.add(criteriaBuilder.equal(root.get("username"),userSearchDTO.getUsername()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
