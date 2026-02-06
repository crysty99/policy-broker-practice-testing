package learning.assignment_insurance.dto.metadata.currency;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class CurrencyViewDTO {

        private Long id;
        private String code;
        private String name;
        private BigDecimal exchangeRateToBase;
        private boolean active;
}
