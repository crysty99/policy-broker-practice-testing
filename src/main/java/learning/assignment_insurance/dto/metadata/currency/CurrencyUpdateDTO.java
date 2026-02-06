package learning.assignment_insurance.dto.metadata.currency;

import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CurrencyUpdateDTO {

    private String name;

    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal exchangeRateToBase;

    private Boolean active;
}
