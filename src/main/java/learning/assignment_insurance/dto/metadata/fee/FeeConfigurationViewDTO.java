package learning.assignment_insurance.dto.metadata.fee;

import learning.assignment_insurance.util.FeeType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class FeeConfigurationViewDTO {
    private Long id;
    private String name;
    private FeeType type;
    private BigDecimal percentage;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private boolean active;
}
