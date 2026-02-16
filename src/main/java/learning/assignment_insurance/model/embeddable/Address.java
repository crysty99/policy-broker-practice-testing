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

    public static Address toEmbeddable(learning.assignment_insurance.generated.model.Address dto) {
        if (dto == null) return null;
        return new Address(dto.getStreet(), dto.getNumber(), dto.getZipCode());
    }

    public static learning.assignment_insurance.generated.model.Address toDto(Address emb) {
        if (emb == null) return null;

        var dto = new learning.assignment_insurance.generated.model.Address();
        dto.setStreet(emb.getStreet());
        dto.setNumber(emb.getNumber());
        dto.setZipCode(emb.getZipCode());
        return dto;
    }
}