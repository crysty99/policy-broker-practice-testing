package learning.assignment_insurance.service.metadata.currency;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.metadata.currency.CurrencyCreateDTO;
import learning.assignment_insurance.dto.metadata.currency.CurrencyUpdateDTO;
import learning.assignment_insurance.dto.metadata.currency.CurrencyViewDTO;
import learning.assignment_insurance.generated.model.PolicyStatus;
import learning.assignment_insurance.model.entity.metadata.Currency;
import learning.assignment_insurance.repository.CurrencyRepository;
import learning.assignment_insurance.repository.PolicyRepository;
//import learning.assignment_insurance.util.PolicyStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyRepository currencyRepository;
    private final PolicyRepository policyRepository;

    public CurrencyServiceImpl(CurrencyRepository currencyRepository,
                                    PolicyRepository policyRepository) {
        this.currencyRepository = currencyRepository;
        this.policyRepository = policyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CurrencyViewDTO> listAll() {
        return currencyRepository.findAll().stream()
                .map(this::mapToView)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CurrencyViewDTO getCurrencyView(Long id) {
        return mapToView(getCurrency(id));
    }

    @Override
    @Transactional
    public CurrencyViewDTO create(CurrencyCreateDTO dto) {
        if (currencyRepository.findByCodeIgnoreCase(dto.getCode()).isPresent()) {
            throw new EntityExistsException("Currency code already exists: " + dto.getCode());
        }

        Currency c = new Currency();
        c.setCode(dto.getCode().trim().toUpperCase());
        c.setName(dto.getName().trim());
        c.setExchangeRateToBase(dto.getExchangeRateToBase());
        c.setActive(Boolean.TRUE.equals(dto.getActive()));

        return mapToView(currencyRepository.save(c));
    }

    @Override
    @Transactional
    public CurrencyViewDTO update(Long id, CurrencyUpdateDTO dto) {
        Currency c = getCurrency(id);

        if (dto.getName() != null && !dto.getName().isBlank()) {
            c.setName(dto.getName().trim());
        }
        if (dto.getExchangeRateToBase() != null) {
            c.setExchangeRateToBase(dto.getExchangeRateToBase());
        }
        if (dto.getActive() != null) {
            handleActiveChange(c, dto.getActive());
        }

        return mapToView(currencyRepository.save(c));
    }

    @Override
    @Transactional
    public CurrencyViewDTO setActive(Long id, boolean active) {
        Currency c = getCurrency(id);
        handleActiveChange(c, active);
        return mapToView(currencyRepository.save(c));
    }

    private void handleActiveChange(Currency c, boolean active) {
        if (!active) {
            boolean usedInActive = policyRepository.existsByCurrencyIdAndStatus(c.getId(), PolicyStatus.ACTIVE);
            if (usedInActive) {
                throw new IllegalStateException("Cannot deactivate currency used by ACTIVE policies.");
            }
        }
        c.setActive(active);
    }

    @Override
    public Currency getCurrency(Long id) {
        return currencyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Currency not found: " + id));
    }

    @Override
    public CurrencyViewDTO mapToView(Currency c) {
        return new CurrencyViewDTO(
                c.getId(),
                c.getCode(),
                c.getName(),
                c.getExchangeRateToBase(),
                c.isActive()
        );
    }
}
