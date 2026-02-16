package learning.assignment_insurance.service.client;

import learning.assignment_insurance.dto.client.IdentifierChangeRequestDTO;
import learning.assignment_insurance.generated.model.ClientType;
import learning.assignment_insurance.model.entity.IdentifierChangeRequest;
//import learning.assignment_insurance.util.ClientType;

public interface IdentifierChangeService {
    IdentifierChangeRequest requestChange(IdentifierChangeRequestDTO dto, String requestedBy);
    void approveRequest(Long reqId, String reviewer);
    void rejectRequest(Long reqId, String reviewer, String comment);
    void validateIdentity(ClientType type, String id);
}
