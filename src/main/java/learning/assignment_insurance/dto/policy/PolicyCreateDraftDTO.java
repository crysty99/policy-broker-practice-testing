package learning.assignment_insurance.dto.policy;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
@Deprecated
@Data
public class PolicyCreateDraftDTO {

    @NotNull
    private Long clientId;
    @NotNull
    private Long buildingId;
    @NotNull
    private Long currencyId;
    @NotNull
    private BigDecimal basePremium;
    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
//    @NotNull
//    private Long brokerUserId;
}
