package learning.assignment_insurance.dto;

import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.util.ClientType;
import lombok.Data;

@Data
public class ClientDTO {

    private ClientType type;

    private String name;

    private String cnp;

    private String cui;

    private String contactEmail;

    private String phoneNumber;

    private Address address;

//    private Set<Building> buildings;
}
