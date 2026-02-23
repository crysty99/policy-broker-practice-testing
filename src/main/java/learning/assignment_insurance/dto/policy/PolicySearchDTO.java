package learning.assignment_insurance.dto.policy;

import learning.assignment_insurance.generated.model.PolicyStatus;
import lombok.Data;

import java.time.LocalDate;
@Deprecated
@Data
public class PolicySearchDTO {
    private Long clientId;
    private Long brokerId;
    private Long buildingId;
    private PolicyStatus status;

    private LocalDate startFrom;
    private LocalDate startTo;
    private LocalDate endFrom;
    private LocalDate endTo;

    private String policyNumber;
}
