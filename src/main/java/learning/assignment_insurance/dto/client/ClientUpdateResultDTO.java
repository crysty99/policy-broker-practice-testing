package learning.assignment_insurance.dto.client;

import learning.assignment_insurance.generated.model.ClientViewDTO;
import learning.assignment_insurance.model.entity.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
@Deprecated
@Data
@AllArgsConstructor
public class ClientUpdateResultDTO {
    public ClientViewDTO client;
    public boolean identifierChangeRequested;
    public Long identifierChangeRequestId;
}
