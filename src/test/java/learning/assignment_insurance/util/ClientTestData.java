package learning.assignment_insurance.util;

import learning.assignment_insurance.dto.client.ClientCreateDTO;
import learning.assignment_insurance.dto.client.ClientUpdateDTO;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.model.entity.Client;

public class ClientTestData {

    private  ClientTestData() {
    }

    public static Address address() {
        return new Address("Street", "10", "400000");
    }

    public static Client existingClient(Long id) {
        Client c = new Client();
        c.setId(id);
        c.setType(ClientType.INDIVIDUAL);
        c.setName("Client 1");
        c.setIdentificationNumber("1234567890123"); // CNP
        c.setContactEmail("client@test.com");
        c.setPhoneNumber("0712345678");
        c.setAddress(address());
        return c;
    }

    public static ClientCreateDTO validCreateDTO() {
        ClientCreateDTO dto = new ClientCreateDTO();
        dto.setType(ClientType.INDIVIDUAL);
        dto.setName("Firstname Lastname");
        dto.setIdentificationNumber("1234567890123");
        dto.setContactEmail("name@test.com");
        dto.setPhoneNumber("0712345678");
        dto.setAddress(address());
        return dto;
    }

    /**
     * Update DTO without requestChange (same id).
     * current identificationNumber to not trigger duplicate check.
     */
    public static ClientUpdateDTO safeUpdateDTO(String currentId) {
        ClientUpdateDTO dto = new ClientUpdateDTO();
        dto.setName("Updated Name");
        dto.setContactEmail("new@test.com");
        dto.setPhoneNumber("0799999999");
        dto.setAddress(address());
        dto.setIdentificationNumber(currentId);
        return dto;
    }

    public static ClientUpdateDTO idChangeDTO(ClientType type, String newId, String reason) {
        ClientUpdateDTO dto = new ClientUpdateDTO();
        dto.setType(type);
        dto.setIdentificationNumber(newId);
        dto.setIdentificationChangeReason(reason);
        return dto;
    }
}
