package learning.assignment_insurance.dto.client;

import learning.assignment_insurance.model.entity.Client;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClientUpdateResultDTO {
    public Client client;
    public boolean identifierChangeRequested;
    public Long identifierChangeRequestId;
}
