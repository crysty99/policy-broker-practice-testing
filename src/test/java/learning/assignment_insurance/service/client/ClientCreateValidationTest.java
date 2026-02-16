package learning.assignment_insurance.service.client;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
//import learning.assignment_insurance.dto.client.ClientCreateDTO;
import learning.assignment_insurance.generated.model.ClientCreateDTO;
import learning.assignment_insurance.util.ClientTestData;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientCreateValidationTest {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void blankIdentificationNumber_fails() {
        ClientCreateDTO dto = ClientTestData.validCreateDTO().identificationNumber(" ");

        Set<ConstraintViolation<ClientCreateDTO>> v = VALIDATOR.validate(dto);

        assertHasViolation(v, "identificationNumber");
    }

    @Test
    void missingType_fails() {
        ClientCreateDTO dto = ClientTestData.validCreateDTO();
        dto.setType(null);

        Set<ConstraintViolation<ClientCreateDTO>> v = VALIDATOR.validate(dto);

        assertHasViolation(v, "type");
    }

    @Test
    void blankName_fails() {
        ClientCreateDTO dto = ClientTestData.validCreateDTO();
        dto.setName(" ");

        Set<ConstraintViolation<ClientCreateDTO>> v = VALIDATOR.validate(dto);

        assertHasViolation(v, "name");
    }

    private static <T> void assertHasViolation(Set<ConstraintViolation<T>> violations, String field) {
        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(field)),
                "Expected violation on field: " + field + ", got: " +
                        violations.stream().map(v -> v.getPropertyPath() + "=" + v.getMessage()).toList()
        );
    }
}
