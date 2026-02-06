package learning.assignment_insurance.repository;

import learning.assignment_insurance.model.entity.geography.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CityRepository extends JpaRepository<City, Long>, JpaSpecificationExecutor<City> {
    List<City> findByCountyIdOrderByName(Long countyId);
    boolean existsByNameIgnoreCaseAndCountyId(String name, Long countyId);

    Optional<City> findByNameIgnoreCaseAndCountyId(String cityName, Long id);
    List<City> findByCountyIdOrderByNameAsc(Long countyId);
}
