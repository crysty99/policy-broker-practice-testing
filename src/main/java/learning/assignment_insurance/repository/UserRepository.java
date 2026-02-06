package learning.assignment_insurance.repository;

import jakarta.validation.constraints.Email;
import learning.assignment_insurance.model.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> getUserById(Long id);
    Optional<User> findUserByUsername(String username);
    boolean existsUserByUsername(String username);

    boolean existsByBrokerCode(String brokerCode);
    boolean existsByEmail(@Email String email);
}
