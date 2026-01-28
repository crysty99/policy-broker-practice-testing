package learning.assignment_insurance.service.client;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import learning.assignment_insurance.dto.client.ClientCreateDTO;
import learning.assignment_insurance.dto.client.ClientUpdateDTO;
import learning.assignment_insurance.dto.client.ClientUpdateResultDTO;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.model.entity.IdentifierChangeRequest;
import learning.assignment_insurance.repository.ClientRepository;
import learning.assignment_insurance.util.ClientTestData;
import learning.assignment_insurance.util.ClientType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class ClientServiceTest {

    @Mock private ClientRepository clientRepository;
    @Mock private IdentifierChangeServiceImpl identifierChangeServiceImpl;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;

    @BeforeEach
    void setup() {
        client = ClientTestData.existingClient(10L);
    }

    @Test
    void getClientById_found_returnsClient() {
        when(clientRepository.findById(10L)).thenReturn(Optional.of(client));

        Client result = clientService.getClientById(10L);

        assertSame(client, result);
        verify(clientRepository).findById(10L);
    }

    @Test
    void getClientById_notFound_throws() {
        when(clientRepository.findById(404L)).thenReturn(Optional.empty());

        EntityNotFoundException ex = assertThrows(EntityNotFoundException.class,
                () -> clientService.getClientById(404L));

        assertTrue(ex.getMessage().contains("Client not found: 404"));
        verify(clientRepository).findById(404L);
    }

    @Test
    void updateClient_happyPathNoRequest_returnsResult() {
        ClientUpdateDTO dto = ClientTestData.safeUpdateDTO(client.getIdentificationNumber());

        when(clientRepository.findById(10L)).thenReturn(Optional.of(client));

        ClientUpdateResultDTO result = clientService.updateClient(10L, dto, "tester");

        assertNotNull(result);
        assertFalse(result.isIdentifierChangeRequested());
        assertNull(result.getIdentifierChangeRequestId());

        assertEquals("Updated Name", result.getClient().getName());
        assertEquals("new@test.com", result.getClient().getContactEmail());
        assertEquals("0799999999", result.getClient().getPhoneNumber());

        verify(identifierChangeServiceImpl, never()).validateIdentity(any(), anyString());
        verify(identifierChangeServiceImpl, never()).requestChange(any(), anyString());
        verify(clientRepository, never()).existsByIdentificationNumber(anyString());
    }

    @Test
    void updateClient_happyPathWithRequest_returnResult() {
        ClientUpdateDTO dto = ClientTestData.idChangeDTO(
                ClientType.INDIVIDUAL,
                "9999999999999",
                "Reason"
        );

        when(clientRepository.findById(10L)).thenReturn(Optional.of(client));
        when(clientRepository.existsByIdentificationNumber("9999999999999")).thenReturn(false);

        doNothing().when(identifierChangeServiceImpl)
                .validateIdentity(ClientType.INDIVIDUAL, "9999999999999");

        IdentifierChangeRequest req = new IdentifierChangeRequest();
        req.setId(77L);
        when(identifierChangeServiceImpl.requestChange(any(), eq("tester"))).thenReturn(req);

        ClientUpdateResultDTO result = clientService.updateClient(10L, dto, "tester");

        assertTrue(result.isIdentifierChangeRequested());
        assertEquals(77L, result.getIdentifierChangeRequestId());

        verify(identifierChangeServiceImpl).validateIdentity(ClientType.INDIVIDUAL, "9999999999999");
        verify(identifierChangeServiceImpl).requestChange(any(), eq("tester"));
    }

    @Test
    void updateClient_TypeWithMissingIdentificationNumber_throws() {
        ClientUpdateDTO dto = new ClientUpdateDTO();
        dto.setType(ClientType.COMPANY);
        // identificationNumber missing

        when(clientRepository.findById(10L)).thenReturn(Optional.of(client));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> clientService.updateClient(10L, dto, "tester"));

        assertTrue(ex.getMessage().contains("type"));
        verify(identifierChangeServiceImpl, never()).requestChange(any(), anyString());
    }

    @Test
    void updateClient_duplicateIdentificationNumber_throws() {
        ClientUpdateDTO dto = new ClientUpdateDTO();
        dto.setIdentificationNumber("DUPLICATE");

        when(clientRepository.findById(10L)).thenReturn(Optional.of(client));
        when(clientRepository.existsByIdentificationNumber("DUPLICATE")).thenReturn(true);

        EntityExistsException ex = assertThrows(EntityExistsException.class,
                () -> clientService.updateClient(10L, dto, "tester"));

        assertTrue(ex.getMessage().contains("Client already exists"));
        verify(identifierChangeServiceImpl, never()).requestChange(any(), anyString());
    }

    @Test
    void createClient_happyPath_returnsClient() {
        ClientCreateDTO dto = ClientTestData.validCreateDTO();

        when(clientRepository.existsByIdentificationNumber(dto.getIdentificationNumber())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client created = clientService.createClient(dto);

        assertNotNull(created);
        assertEquals(dto.getType(), created.getType());
        assertEquals(dto.getName(), created.getName());
        assertEquals(dto.getIdentificationNumber(), created.getIdentificationNumber());
        assertEquals(dto.getContactEmail(), created.getContactEmail());

        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void createClient_duplicateIdentificationNumber_throws() {
        ClientCreateDTO dto = ClientTestData.validCreateDTO();

        when(clientRepository.existsByIdentificationNumber(dto.getIdentificationNumber())).thenReturn(true);

        assertThrows(EntityExistsException.class, () -> clientService.createClient(dto));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void deleteClient_exists_returnsTrue() {
        when(clientRepository.existsById(10L)).thenReturn(true);

        boolean result = clientService.deleteClient(10L);

        assertTrue(result);
        verify(clientRepository).deleteById(10L);
    }

    @Test
    void deleteClient_notFound_throws() {
        when(clientRepository.existsById(404L)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> clientService.deleteClient(404L));
        verify(clientRepository, never()).deleteById(anyLong());
    }
}