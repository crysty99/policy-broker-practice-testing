package learning.assignment_insurance.dto.client;

//import learning.assignment_insurance.util.ClientType;
import learning.assignment_insurance.generated.model.ClientType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class IdentifierChangeRequestDTO {
    public Long clientId;
    private ClientType requestedType;
    public String requestedIdentifier;
    public String reason;
}
