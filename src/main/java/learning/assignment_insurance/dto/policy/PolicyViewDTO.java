package learning.assignment_insurance.dto.policy;

//import learning.assignment_insurance.util.PolicyStatus;
import learning.assignment_insurance.generated.model.PolicyStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
@Deprecated
@Data
@AllArgsConstructor
public class PolicyViewDTO {
    private Long id;
    private String policyNumber;
    private Long clientId;
    private String clientName;
    private Long buildingId;
    private Long brokerId;
    private String brokerUsername;
    private PolicyStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal basePremium;
    private BigDecimal finalPremium;
    private String currencyCode;
}
