package learning.assignment_insurance.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import learning.assignment_insurance.generated.model.ClientType;
import learning.assignment_insurance.model.embeddable.Address;
//import learning.assignment_insurance.util.ClientType;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="clients")
@Data
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClientType type;

    @Column(nullable = false)
    @Size(min = 2, max = 200, message = "Name must be between 2 and 200 characters")
    private String name;

    @Column(unique = true, nullable = false)
    private String identificationNumber; // cnp/cui

    @Column
    @Email
    private String contactEmail;

    @Column
    @Size(min = 2, max = 20, message = "Phone number must be between 2 and 20 characters")
    private String phoneNumber;

    @Embedded
    private Address address;

//    @OneToMany(mappedBy = "owner", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
//    private Set<Building> buildings = new HashSet<>();

//    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
//    @JoinColumn(name = "policiesId")
//    private Set<Policies> policies;
}
