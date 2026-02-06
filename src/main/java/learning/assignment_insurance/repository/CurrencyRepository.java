package learning.assignment_insurance.repository;

import learning.assignment_insurance.model.entity.metadata.Currency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CurrencyRepository extends JpaRepository<Currency, Long> {
    Optional<Currency> findByCodeIgnoreCase(String code);

    List<Currency> findAllByActiveTrue();
}