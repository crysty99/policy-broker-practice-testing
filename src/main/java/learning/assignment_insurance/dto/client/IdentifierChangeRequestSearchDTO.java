package learning.assignment_insurance.dto.client;

import learning.assignment_insurance.util.ClientType;
import learning.assignment_insurance.util.RequestStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class IdentifierChangeRequestSearchDTO {
    private RequestStatus status;
    private Long clientId;
    private String requestedBy;
    private String reviewedBy;
    private ClientType requestedType;
    private String requestedIdentifier;
    private LocalDateTime requestedAtFrom;
    private LocalDateTime requestedAtTo;
}
