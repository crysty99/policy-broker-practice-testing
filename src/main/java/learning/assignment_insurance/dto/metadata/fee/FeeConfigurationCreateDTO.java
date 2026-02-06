package learning.assignment_insurance.dto.metadata.fee;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import learning.assignment_insurance.util.FeeType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FeeConfigurationCreateDTO {

    @NotBlank
    private String name;

    @NotNull
    private FeeType type;

    @NotNull
    @DecimalMin(value = "-1.0") // -100%
    @DecimalMax(value = "1.0")  // +100%
    private BigDecimal percentage;

    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    @NotNull
    private Boolean active;
}
