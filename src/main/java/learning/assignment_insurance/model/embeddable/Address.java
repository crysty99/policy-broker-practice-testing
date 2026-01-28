package learning.assignment_insurance.model.embeddable;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class Address {

    @Size(min = 1, max = 1000, message = "Street must be between 1 and 100 characters")
    private String street;

    @Size(min = 1, max = 100, message = "Number must be between 1 and 100 characters")
    private String number;

    @Size(min = 1, max = 100, message = "ZipCode must be between 1 and 100 characters")
    private String zipCode;
}