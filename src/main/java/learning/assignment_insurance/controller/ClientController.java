package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
//import learning.assignment_insurance.dto.client.ClientCreateDTO;
//import learning.assignment_insurance.dto.client.ClientSearchDTO;
//import learning.assignment_insurance.dto.client.ClientUpdateDTO;
//import learning.assignment_insurance.dto.client.ClientUpdateResultDTO;
import learning.assignment_insurance.generated.api.ClientManagementApi;
import learning.assignment_insurance.generated.model.*;
import learning.assignment_insurance.service.client.ClientSearchServiceImpl;
import learning.assignment_insurance.service.client.ClientServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@PreAuthorize("hasRole('BROKER')")
public class ClientController implements ClientManagementApi {

    private final ClientServiceImpl clientServiceImpl;
    private final ClientSearchServiceImpl clientSearchServiceImpl;

    @Autowired
    public ClientController(ClientServiceImpl clientServiceImpl,  ClientSearchServiceImpl clientSearchServiceImpl) {
        this.clientServiceImpl = clientServiceImpl;
        this.clientSearchServiceImpl = clientSearchServiceImpl;
    }

    @Override
    public ResponseEntity<ClientUpdateResultDTO> updateClient(Long userId, ClientUpdateDTO clientUpdateDTO) {
        String actor = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return ResponseEntity.ok(clientServiceImpl.updateClient(userId, clientUpdateDTO, actor));
    }

    @Override
    public ResponseEntity<ClientViewDTO> getClientById(Long id) {
        return ResponseEntity.ok(clientServiceImpl.getClientView(id));
    }

    @Override
    public ResponseEntity<ClientViewDTO> createClient(ClientCreateDTO clientCreateDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientServiceImpl.createClient(clientCreateDTO));
    }

    @Override
    public ResponseEntity<Boolean> deleteClient(Long id) {
        return ResponseEntity.ok(clientServiceImpl.deleteClient(id));
    }

    @Override
    public ResponseEntity<ClientViewDTOPage> searchClients(ClientSearchDTO dto, Integer page, Integer size, String sort) {
        var result = clientSearchServiceImpl.search(dto, page, size, sort);
        return ResponseEntity.ok(clientSearchServiceImpl.toView(result));
    }
}

