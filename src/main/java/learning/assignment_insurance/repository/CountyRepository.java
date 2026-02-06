package learning.assignment_insurance.repository;

import learning.assignment_insurance.model.entity.geography.County;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CountyRepository extends JpaRepository<County, Long>, JpaSpecificationExecutor<County> {
    List<County> findByCountryIdOrderByName(Long countryId);
    boolean existsByNameIgnoreCaseAndCountryId(String name, Long countryId);

    Optional<County> findByNameIgnoreCaseAndCountryId(String countyName, Long id);
    List<County> findByCountryIdOrderByNameAsc(Long countryId);
}
