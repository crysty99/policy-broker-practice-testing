package learning.assignment_insurance.dto.metadata.fee;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import learning.assignment_insurance.util.FeeType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class FeeConfigurationUpdateDTO {

    private String name;

    private FeeType type;

    @DecimalMin(value = "-1.0")
    @DecimalMax(value = "1.0")
    private BigDecimal percentage;

    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;

    private Boolean active;
}
