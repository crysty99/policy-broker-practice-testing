package learning.assignment_insurance.service.metadata.currency;

import learning.assignment_insurance.dto.metadata.currency.CurrencyCreateDTO;
import learning.assignment_insurance.dto.metadata.currency.CurrencyUpdateDTO;
import learning.assignment_insurance.dto.metadata.currency.CurrencyViewDTO;
import learning.assignment_insurance.model.entity.metadata.Currency;

import java.util.List;

public interface CurrencyService {

    List<CurrencyViewDTO> listAll();

    Currency getCurrency(Long id);

    CurrencyViewDTO getCurrencyView(Long id);

    CurrencyViewDTO create(CurrencyCreateDTO dto);

    CurrencyViewDTO update(Long id, CurrencyUpdateDTO dto);

    CurrencyViewDTO setActive(Long id, boolean active);

    CurrencyViewDTO mapToView(Currency c);
}
