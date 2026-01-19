package learning.assignment_insurance.service.client;

import learning.assignment_insurance.dto.ClientDTO;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.repository.ClientRepository;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    @Autowired
    public ClientServiceImpl(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Client getClientById(Long id) {
        throw new NotImplementedException();
    }

    public Client updateClient(Long id, ClientDTO clientDTO) {
        throw new NotImplementedException();
    }

    public Client createClient(ClientDTO clientDTO) {
        throw new NotImplementedException();
    }

    public boolean deleteClient(Long id) {
        throw new NotImplementedException();
    }
}
