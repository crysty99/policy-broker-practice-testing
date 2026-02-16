package learning.assignment_insurance.service.client;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
//import learning.assignment_insurance.dto.client.ClientCreateDTO;
//import learning.assignment_insurance.dto.client.ClientUpdateDTO;
//import learning.assignment_insurance.dto.client.ClientUpdateResultDTO;
import learning.assignment_insurance.dto.client.IdentifierChangeRequestDTO;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.model.entity.IdentifierChangeRequest;
import learning.assignment_insurance.repository.ClientRepository;
//import learning.assignment_insurance.util.ClientType;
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
    public ClientViewDTO getClientView(Long id) {
        return mapToView(getClient(id));
    }

    @Override
    public Client getClient(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Client not found: " + id));
    }

    @Override
    @Transactional
    public ClientUpdateResultDTO updateClient(Long id, ClientUpdateDTO dto, String actor) {
        Client client = getClient(id);

        if (dto.getName().isPresent() && !dto.getName().get().isBlank()) client.setName(dto.getName().get());
        if (dto.getContactEmail().isPresent()) client.setContactEmail(dto.getContactEmail().get());
        if (dto.getPhoneNumber().isPresent()) client.setPhoneNumber(dto.getPhoneNumber().get());
        if (dto.getAddress() != null) client.setAddress(Address.toEmbeddable(dto.getAddress()));

        boolean requested = false;
        Long reqId = null;

        boolean typeProvided = dto.getType() != null;
        boolean idProvided = dto.getIdentificationNumber().isPresent() && !dto.getIdentificationNumber().get().isBlank();

        if (idProvided && !client.getIdentificationNumber().equals(dto.getIdentificationNumber().get()) && clientRepository.existsByIdentificationNumber(dto.getIdentificationNumber().get())) {
            throw new EntityExistsException("Client already exists: " + dto.getIdentificationNumber());
        }

        if (typeProvided && !idProvided) {
            throw new IllegalArgumentException("If 'type' is provided, 'identificationNumber' must also be provided.");
        }

        if (idProvided) {
            ClientType effectiveType = typeProvided ? dto.getType() : client.getType();

            boolean sameType = (effectiveType == client.getType());
            boolean sameId = dto.getIdentificationNumber().get().equals(client.getIdentificationNumber());
            if (!(sameType && sameId)) {

                identifierChangeService.validateIdentity(effectiveType, dto.getIdentificationNumber().get());
                IdentifierChangeRequest req = identifierChangeService.requestChange(
                        new IdentifierChangeRequestDTO(id,
                                effectiveType,
                                dto.getIdentificationNumber().get(),
                                (dto.getIdentificationChangeReason() == null || dto.getIdentificationChangeReason().get().isBlank())
                                        ? "Requested via client patch"
                                        : dto.getIdentificationChangeReason().get()),
                        actor
                );
                requested = true;
                reqId = req.getId();
            }
        }

        return new ClientUpdateResultDTO().client(mapToView(client)).requested(requested).requestId(reqId);
    }

    @Override
    @Transactional
    public ClientViewDTO createClient(ClientCreateDTO clientCreateDTO) {
        if (clientRepository.existsByIdentificationNumber(clientCreateDTO.getIdentificationNumber())) throw new EntityExistsException("Client already exists: " + clientCreateDTO.getIdentificationNumber());
        Client client = new Client();
        client.setType(clientCreateDTO.getType());
        client.setName(clientCreateDTO.getName());
        client.setIdentificationNumber(clientCreateDTO.getIdentificationNumber());
        client.setContactEmail(clientCreateDTO.getContactEmail());
        client.setPhoneNumber(clientCreateDTO.getPhoneNumber());
        client.setAddress(Address.toEmbeddable(clientCreateDTO.getAddress()));
        return mapToView(clientRepository.save(client));
    }

    @Override
    public Boolean deleteClient(Long id) {
        if (clientRepository.existsById(id)) {
            clientRepository.deleteById(id);
            return true;
        } else throw  new EntityNotFoundException("Client not found: " + id);
    }

    @Override
    public ClientViewDTO mapToView(Client client) {
        return new ClientViewDTO()
                .id(client.getId())
                .type(client.getType())
                .name(client.getName())
                .identificationNumber(client.getIdentificationNumber())
                .contactEmail(client.getContactEmail())
                .phoneNumber(client.getPhoneNumber())
                .address(Address.toDto(client.getAddress()));
    }
}
