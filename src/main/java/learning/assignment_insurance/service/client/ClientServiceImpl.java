package learning.assignment_insurance.service.client;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.client.ClientCreateDTO;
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
    private final IdentifierChangeService identifierChangeService;

    @Autowired
    public ClientServiceImpl(ClientRepository clientRepository, IdentifierChangeServiceImpl identifierChangeService) {
        this.clientRepository = clientRepository;
        this.identifierChangeService = identifierChangeService;
    }

    @Override
    public Client getClientById(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Client not found: " + id));
    }

    @Override
    @Transactional
    public ClientUpdateResultDTO updateClient(Long id, ClientUpdateDTO dto, String actor) {
        Client client = getClientById(id);

        if (dto.getName() != null && !dto.getName().isBlank()) client.setName(dto.getName());
        if (dto.getContactEmail() != null) client.setContactEmail(dto.getContactEmail());
        if (dto.getPhoneNumber() != null) client.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getAddress() != null) client.setAddress(dto.getAddress());

        boolean requested = false;
        Long reqId = null;

        boolean typeProvided = dto.getType() != null;
        boolean idProvided = dto.getIdentificationNumber() != null && !dto.getIdentificationNumber().isBlank();

        if (idProvided && !client.getIdentificationNumber().equals(dto.getIdentificationNumber()) && clientRepository.existsByIdentificationNumber(dto.getIdentificationNumber())) {
            throw new EntityExistsException("Client already exists: " + dto.getIdentificationNumber());
        }

        if (typeProvided && !idProvided) {
            throw new IllegalArgumentException("If 'type' is provided, 'identificationNumber' must also be provided.");
        }

        if (idProvided) {
            ClientType effectiveType = typeProvided ? dto.getType() : client.getType();

            boolean sameType = (effectiveType == client.getType());
            boolean sameId = dto.getIdentificationNumber().equals(client.getIdentificationNumber());
            if (!(sameType && sameId)) {

                identifierChangeService.validateIdentity(effectiveType, dto.getIdentificationNumber());
                IdentifierChangeRequest req = identifierChangeService.requestChange(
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

    @Override
    @Transactional
    public Client createClient(ClientCreateDTO clientCreateDTO) {
        if (clientRepository.existsByIdentificationNumber(clientCreateDTO.getIdentificationNumber())) throw new EntityExistsException("Client already exists: " + clientCreateDTO.getIdentificationNumber());
        Client client = new Client();
        client.setType(clientCreateDTO.getType());
        client.setName(clientCreateDTO.getName());
        client.setIdentificationNumber(clientCreateDTO.getIdentificationNumber());
        client.setContactEmail(clientCreateDTO.getContactEmail());
        client.setPhoneNumber(clientCreateDTO.getPhoneNumber());
        client.setAddress(clientCreateDTO.getAddress());
        return clientRepository.save(client);
    }

    @Override
    public boolean deleteClient(Long id) {
        if (clientRepository.existsById(id)) {
            clientRepository.deleteById(id);
            return true;
        } else throw  new EntityNotFoundException("Client not found: " + id);
    }
}
