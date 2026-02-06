package learning.assignment_insurance.repository;

import learning.assignment_insurance.model.entity.Policy;
import learning.assignment_insurance.util.PolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface PolicyRepository extends JpaRepository<Policy, Long>, JpaSpecificationExecutor<Policy> {

    Optional<Policy> findByPolicyNumber(String policyNumber);

    Page<Policy> findByClientId(Long clientId, Pageable pageable);

    Page<Policy> findByBrokerId(Long brokerId, Pageable pageable);

    Page<Policy> findByStatus(PolicyStatus status, Pageable pageable);

    Page<Policy> findByClientIdAndStatus(Long clientId, PolicyStatus status, Pageable pageable);

    Page<Policy> findByBrokerIdAndStatus(Long brokerId, PolicyStatus status, Pageable pageable);

    boolean existsByPolicyNumber(String policyNumber);

    boolean existsByCurrencyIdAndStatus(Long currencyId, PolicyStatus status);
}