package learning.assignment_insurance.repository;

import learning.assignment_insurance.model.entity.Geography;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface GeographyRepository extends JpaRepository<Geography, Long>, JpaSpecificationExecutor<Geography> {
}
