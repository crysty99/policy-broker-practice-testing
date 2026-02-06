package learning.assignment_insurance.dto.metadata.currency;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CurrencyCreateDTO {

    @NotBlank
    private String code; // RON, EUR

    @NotBlank
    private String name;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal exchangeRateToBase;

    @NotNull
    private Boolean active;
}
