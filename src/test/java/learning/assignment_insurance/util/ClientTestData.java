package learning.assignment_insurance.util;

import learning.assignment_insurance.generated.model.ClientCreateDTO;
import learning.assignment_insurance.generated.model.ClientUpdateDTO;
import learning.assignment_insurance.generated.model.ClientType;
import learning.assignment_insurance.generated.model.Address;
import learning.assignment_insurance.model.entity.Client;

public class ClientTestData {

    private  ClientTestData() {
    }

    public static Address address() {
        return new Address().street("Street").number("10").zipCode("400000");
    }

    public static Client existingClient(Long id) {
        Client c = new Client();
        c.setId(id);
        c.setType(ClientType.INDIVIDUAL);
        c.setName("Client 1");
        c.setIdentificationNumber("1234567890123"); // CNP
        c.setContactEmail("client@test.com");
        c.setPhoneNumber("0712345678");
        c.setAddress(learning.assignment_insurance.model.embeddable.Address.toEmbeddable(address()));
        return c;
    }

    public static ClientCreateDTO validCreateDTO() {
        return new ClientCreateDTO()
                .type(ClientType.INDIVIDUAL)
                .name("Firstname Lastname")
                .identificationNumber("1234567890123")
                .contactEmail("name@test.com")
                .phoneNumber("0712345678")
                .address(address());
    }

    /**
     * Update DTO without requestChange (same id).
     * current identificationNumber to not trigger duplicate check.
     */
    public static ClientUpdateDTO safeUpdateDTO(String currentId) {
        return new ClientUpdateDTO()
                .name("Updated Name")
                .contactEmail("new@test.com")
                .phoneNumber("0799999999")
                .address(address())
                .identificationNumber(currentId);
    }

    public static ClientUpdateDTO idChangeDTO(ClientType type, String newId, String reason) {
        return new ClientUpdateDTO()
                .type(type)
                .identificationNumber(newId)
                .identificationChangeReason(reason);
    }
}
