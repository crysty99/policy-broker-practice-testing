package learning.assignment_insurance.repository;

import learning.assignment_insurance.model.entity.geography.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CountryRepository extends JpaRepository<Country, Long>, JpaSpecificationExecutor<Country> {
    boolean existsByNameIgnoreCase(String name);

    Optional<Country> findByNameIgnoreCase(String countryName);

    List<Country> findAllByOrderByNameAsc();
}
