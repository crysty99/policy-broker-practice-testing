package learning.assignment_insurance.dto.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.util.ClientType;
import lombok.Data;
@Deprecated
@Data
public class ClientUpdateDTO {

    private String identificationNumber;

    private String identificationChangeReason;

    private ClientType type;

    private String name;

    @Email
    private String contactEmail;

    private String phoneNumber;

    private Address address;
}
