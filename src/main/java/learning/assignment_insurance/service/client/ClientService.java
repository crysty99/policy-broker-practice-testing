package learning.assignment_insurance.service.client;

import learning.assignment_insurance.dto.client.ClientDTO;
import learning.assignment_insurance.dto.client.ClientUpdateDTO;
import learning.assignment_insurance.dto.client.ClientUpdateResultDTO;
import learning.assignment_insurance.model.entity.Client;

public interface ClientService {

    Client getClientById(Long id);
    ClientUpdateResultDTO updateClient(Long id, ClientUpdateDTO clientUpdateDTO, String actor);
    Client createClient(ClientDTO clientDTO);
    boolean deleteClient(Long id);
}
