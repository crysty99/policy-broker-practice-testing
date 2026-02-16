package learning.assignment_insurance.dto.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.util.ClientType;
import lombok.Data;

@Deprecated
@Data
public class ClientCreateDTO {

    @NotBlank
    private String identificationNumber;

    @NotNull
    private ClientType type;

    @NotBlank
    private String name;

    @Email
    private String contactEmail;

    private String phoneNumber;

    private Address address;
}