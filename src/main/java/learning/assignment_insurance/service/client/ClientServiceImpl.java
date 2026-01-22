package learning.assignment_insurance.service.client;

import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.client.ClientDTO;
import learning.assignment_insurance.dto.client.ClientUpdateDTO;
import learning.assignment_insurance.dto.client.ClientUpdateResultDTO;
import learning.assignment_insurance.dto.client.IdentifierChangeRequestDTO;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.model.entity.IdentifierChangeRequest;
import learning.assignment_insurance.repository.ClientRepository;
import learning.assignment_insurance.util.ClientType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final IdentifierChangeServiceImpl identifierChangeServiceImpl;

    @Autowired
    public ClientServiceImpl(ClientRepository clientRepository, IdentifierChangeServiceImpl identifierChangeServiceImpl) {
        this.clientRepository = clientRepository;
        this.identifierChangeServiceImpl = identifierChangeServiceImpl;
    }

    public Client getClientById(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Client not found: " + id));
    }

    @Transactional
    public ClientUpdateResultDTO updateClient(Long id, ClientUpdateDTO dto, String actor) {
        Client client = getClientById(id);

        if (dto.getName() != null) client.setName(dto.getName());
        if (dto.getContactEmail() != null) client.setContactEmail(dto.getContactEmail());
        if (dto.getPhoneNumber() != null) client.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getAddress() != null) client.setAddress(dto.getAddress());

        boolean requested = false;
        Long reqId = null;

        boolean typeProvided = dto.getType() != null;
        boolean idProvided = dto.getIdentificationNumber() != null && !dto.getIdentificationNumber().isBlank();

        if (typeProvided && !idProvided) {
            throw new IllegalArgumentException("If 'type' is provided, 'identificationNumber' must also be provided.");
        }

        if (idProvided) {
            ClientType effectiveType = typeProvided ? dto.getType() : client.getType();

            identifierChangeServiceImpl.validateIdentity(effectiveType, dto.getIdentificationNumber());

            boolean sameType = (effectiveType == client.getType());
            boolean sameId = dto.getIdentificationNumber().equals(client.getIdentificationNumber());
            if (!(sameType && sameId)) {

                IdentifierChangeRequest req = identifierChangeServiceImpl.requestChange(
                        new IdentifierChangeRequestDTO(id,
                                effectiveType,
                                dto.getIdentificationNumber(),
                                (dto.getIdentificationChangeReason() == null || dto.getIdentificationChangeReason().isBlank())
                                        ? "Requested via client patch"
                                        : dto.getIdentificationChangeReason()),
                        actor
                );
                requested = true;
                reqId = req.getId();
            }
        }

        return new ClientUpdateResultDTO(client, requested, reqId);
    }

    @Transactional
    public Client createClient(ClientDTO clientDTO) {
        Client client = new Client();
        client.setType(clientDTO.getType());
        client.setName(clientDTO.getName());
        client.setIdentificationNumber(clientDTO.getIdentificationNumber());
        client.setContactEmail(clientDTO.getContactEmail());
        client.setPhoneNumber(clientDTO.getPhoneNumber());
        client.setAddress(clientDTO.getAddress());
        return clientRepository.save(client);
    }

    public boolean deleteClient(Long id) {
        if (clientRepository.existsById(id)) {
            clientRepository.deleteById(id);
            return true;
        } else throw  new EntityNotFoundException("Client not found: " + id);
    }
}
