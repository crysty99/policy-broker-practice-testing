package learning.assignment_insurance.service.client;

import learning.assignment_insurance.dto.ClientDTO;
import learning.assignment_insurance.model.entity.Client;

public interface ClientService {

    Client getClientById(Long id);
    Client updateClient(Long id, ClientDTO clientDTO);
    Client createClient(ClientDTO clientDTO);
    boolean deleteClient(Long id);
}
