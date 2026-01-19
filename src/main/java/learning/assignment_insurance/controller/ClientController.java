package learning.assignment_insurance.controller;

import jakarta.validation.Valid;
import learning.assignment_insurance.dto.ClientDTO;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.service.client.ClientServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@PreAuthorize("hasRole('BROKER')")
public class ClientController {

    private final ClientServiceImpl clientServiceImpl;

    @Autowired
    public ClientController(ClientServiceImpl clientServiceImpl) {
        this.clientServiceImpl = clientServiceImpl;
    }

    @PutMapping("/updateClient")
    public ResponseEntity<Client> updateClient(@RequestParam("id") Long userId, @Valid @RequestBody ClientDTO clientDTO) {
        return ResponseEntity.ok(clientServiceImpl.updateClient(userId, clientDTO));
    }

    @GetMapping("/getClientById")
    public ResponseEntity<Object> getClientById(@RequestParam("id") Long id) {
        return ResponseEntity.ok(clientServiceImpl.getClientById(id));
    }

    @PostMapping("/createClient")
    public ResponseEntity<Object> createClient(@Valid @RequestBody ClientDTO clientDTO) {
        return ResponseEntity.ok(clientServiceImpl.createClient(clientDTO));
    }

    @DeleteMapping("/deleteClient")
    public ResponseEntity<Object> deleteClient(@RequestParam("id") Long id) {
        return ResponseEntity.ok(clientServiceImpl.deleteClient(id));
    }
}

