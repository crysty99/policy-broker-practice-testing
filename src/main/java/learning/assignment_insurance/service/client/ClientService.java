package learning.assignment_insurance.service.client;

//import learning.assignment_insurance.dto.client.ClientCreateDTO;
//import learning.assignment_insurance.dto.client.ClientUpdateDTO;
//import learning.assignment_insurance.dto.client.ClientUpdateResultDTO;
import learning.assignment_insurance.generated.model.ClientCreateDTO;
import learning.assignment_insurance.generated.model.ClientUpdateDTO;
import learning.assignment_insurance.generated.model.ClientUpdateResultDTO;
import learning.assignment_insurance.generated.model.ClientViewDTO;
import learning.assignment_insurance.model.entity.Client;

public interface ClientService {

    ClientViewDTO getClientView(Long id);

    Client getClient(Long id);

    ClientUpdateResultDTO updateClient(Long id, ClientUpdateDTO clientUpdateDTO, String actor);

    ClientViewDTO createClient(ClientCreateDTO clientCreateDTO);

    Boolean deleteClient(Long id);

    ClientViewDTO mapToView(Client client);
}
