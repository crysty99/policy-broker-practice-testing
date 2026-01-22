package learning.assignment_insurance.repository;

import learning.assignment_insurance.model.entity.IdentifierHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdentifierHistoryRepository extends JpaRepository<IdentifierHistory, Long> {}

