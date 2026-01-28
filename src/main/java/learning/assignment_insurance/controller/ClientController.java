package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
import learning.assignment_insurance.dto.client.ClientCreateDTO;
import learning.assignment_insurance.dto.client.ClientSearchDTO;
import learning.assignment_insurance.dto.client.ClientUpdateDTO;
import learning.assignment_insurance.dto.client.ClientUpdateResultDTO;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.service.client.ClientSearchServiceImpl;
import learning.assignment_insurance.service.client.ClientServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Validated
@RestController
@PreAuthorize("hasRole('BROKER')")
public class ClientController {

    private final ClientServiceImpl clientServiceImpl;
    private final ClientSearchServiceImpl clientSearchServiceImpl;

    @Autowired
    public ClientController(ClientServiceImpl clientServiceImpl,  ClientSearchServiceImpl clientSearchServiceImpl) {
        this.clientServiceImpl = clientServiceImpl;
        this.clientSearchServiceImpl = clientSearchServiceImpl;
    }

    @PatchMapping("/updateClient")
    public ResponseEntity<ClientUpdateResultDTO> updateClient(@RequestParam("id") Long userId, @Valid @RequestBody ClientUpdateDTO clientUpdateDTO, Principal principal) {
        return ResponseEntity.ok(clientServiceImpl.updateClient(userId, clientUpdateDTO, principal.getName()));
    }

    @GetMapping("/getClientById")
    public ResponseEntity<Object> getClientById(@RequestParam("id") Long id) {
        return ResponseEntity.ok(clientServiceImpl.getClientById(id));
    }

    @PostMapping("/createClient")
    public ResponseEntity<Object> createClient(@Valid @RequestBody ClientCreateDTO clientCreateDTO) {
        return ResponseEntity.ok(clientServiceImpl.createClient(clientCreateDTO));
    }

    @DeleteMapping("/deleteClient")
    public ResponseEntity<Object> deleteClient(@RequestParam("id") Long id) {
        return ResponseEntity.ok(clientServiceImpl.deleteClient(id));
    }

    @PostMapping("/searchClients")
    public Page<Client> searchClients(@Valid @RequestBody ClientSearchDTO dto,
                                      @RequestParam(defaultValue = "0") Integer page,
                                      @RequestParam(defaultValue = "20") Integer size,
                                      @RequestParam(defaultValue = "[]") String sort) {
        return clientSearchServiceImpl.search(dto, page, size, sort);
    }
}

