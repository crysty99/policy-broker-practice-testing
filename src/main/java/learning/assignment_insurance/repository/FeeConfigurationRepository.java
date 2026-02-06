package learning.assignment_insurance.repository;

import learning.assignment_insurance.model.entity.metadata.FeeConfiguration;
import learning.assignment_insurance.util.FeeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface FeeConfigurationRepository extends JpaRepository<FeeConfiguration, Long> {

    @Query("""
        select f from FeeConfiguration f
        where f.active = true
          and (f.effectiveFrom is null or f.effectiveFrom <= :today)
          and (f.effectiveTo is null or f.effectiveTo >= :today)
    """)
    List<FeeConfiguration> findActiveForDate(LocalDate today);

    List<FeeConfiguration> findByActiveTrueAndType(FeeType type);
}
