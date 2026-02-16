package learning.assignment_insurance.service.client;

import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.client.IdentifierChangeRequestDTO;
import learning.assignment_insurance.generated.model.ClientType;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.model.entity.IdentifierChangeRequest;
import learning.assignment_insurance.model.entity.IdentifierHistory;
import learning.assignment_insurance.repository.ClientRepository;
import learning.assignment_insurance.repository.IdentifierChangeRequestRepository;
import learning.assignment_insurance.repository.IdentifierHistoryRepository;
//import learning.assignment_insurance.util.ClientType;
//import learning.assignment_insurance.util.ClientType;
import learning.assignment_insurance.util.RequestStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class IdentifierChangeServiceImpl implements IdentifierChangeService {

    private final ClientRepository clientRepository;
    private final IdentifierChangeRequestRepository identifierChangeRequestRepository;
    private final IdentifierHistoryRepository identifierHistoryRepository;

    @Autowired
    public IdentifierChangeServiceImpl(ClientRepository clientRepository, IdentifierChangeRequestRepository identifierChangeRequestRepository, IdentifierHistoryRepository identifierHistoryRepository) {
        this.clientRepository = clientRepository;
        this.identifierChangeRequestRepository = identifierChangeRequestRepository;
        this.identifierHistoryRepository = identifierHistoryRepository;
    }

    @Transactional
    public IdentifierChangeRequest requestChange(IdentifierChangeRequestDTO dto, String requestedBy) {
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found: " + dto.getClientId()));

        ClientType requestedType = dto.getRequestedType();
        if (requestedType == null) {
            throw new IllegalArgumentException("requestedType is required.");
        }

        String requestedIdentifier = dto.getRequestedIdentifier();
        if (requestedIdentifier == null || requestedIdentifier.isBlank()) {
            throw new IllegalArgumentException("requestedIdentifier is required.");
        }

        validateIdentity(requestedType, requestedIdentifier);

        boolean sameType = requestedType == client.getType();
        boolean sameIdentifier = requestedIdentifier.equals(client.getIdentificationNumber());
        if (sameType && sameIdentifier) {
            throw new IllegalArgumentException("Requested identity is the same as current.");
        }

        if (identifierChangeRequestRepository.existsPendingForClient(client.getId(), RequestStatus.PENDING)) {
            throw new IllegalStateException("There is already a pending change request for this client.");
        }

        IdentifierChangeRequest req = new IdentifierChangeRequest();
        req.setClient(client);
        req.setRequestedType(requestedType);
        req.setRequestedIdentifier(requestedIdentifier);
        req.setReason(dto.getReason());
        req.setRequestedBy(requestedBy);
        req.setRequestedAt(LocalDateTime.now());
        req.setStatus(RequestStatus.PENDING);

        return identifierChangeRequestRepository.save(req);
    }

    @Transactional
    public void approveRequest(Long reqId, String reviewer) {
        IdentifierChangeRequest req = identifierChangeRequestRepository.findById(reqId)
                .orElseThrow(() -> new EntityNotFoundException("Request not found: " + reqId));

        if (req.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Request is not pending");
        }

        Client client = clientRepository.findById(req.getClient().getId())
                .orElseThrow(() -> new EntityNotFoundException("Client not found"));

        if (clientRepository.existsByIdentificationNumber(req.getRequestedIdentifier())) {
            throw new DataIntegrityViolationException("Identifier already in use");
        }

        // create history
        IdentifierHistory hist = new IdentifierHistory();
        hist.setClient(client);
        hist.setOldIdentifier(client.getIdentificationNumber());
        hist.setChangedBy(reviewer);
        hist.setChangedAt(LocalDateTime.now());
        hist.setReason(req.getReason());
        identifierHistoryRepository.save(hist);

        // update client
        client.setIdentificationNumber(req.getRequestedIdentifier());
        clientRepository.save(client);

        // update request
        req.setStatus(RequestStatus.APPROVED);
        req.setReviewedBy(reviewer);
        req.setReviewedAt(LocalDateTime.now());
        req.setReviewComment("Approved");
        identifierChangeRequestRepository.save(req);
    }

    @Transactional
    public void rejectRequest(Long reqId, String reviewer, String comment) {
        IdentifierChangeRequest req = identifierChangeRequestRepository.findById(reqId)
                .orElseThrow(() -> new EntityNotFoundException("Request not found: " + reqId));

        if (req.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Request is not pending");
        }

        req.setStatus(RequestStatus.REJECTED);
        req.setReviewedBy(reviewer);
        req.setReviewedAt(LocalDateTime.now());
        req.setReviewComment(comment);
        identifierChangeRequestRepository.save(req);
    }

    @Override
    public void validateIdentity(ClientType type, String id) {
        if (type == null) throw new IllegalArgumentException("Client type is required");
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Identification number is required");

        switch (type) {
            case ClientType.INDIVIDUAL -> {
                if (!id.matches("\\d{13}")) throw new IllegalArgumentException("Invalid CNP");
            }
            case ClientType.COMPANY -> {
                if (!id.matches("(RO)?\\d{2,10}")) throw new IllegalArgumentException("Invalid CUI");
            }
        }
    }
}
