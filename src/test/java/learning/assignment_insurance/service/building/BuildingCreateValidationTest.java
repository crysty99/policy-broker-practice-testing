package learning.assignment_insurance.service.building;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
//import learning.assignment_insurance.dto.building.BuildingCreateDTO;
import learning.assignment_insurance.generated.model.BuildingCreateDTO;
import org.junit.jupiter.api.Test;
import learning.assignment_insurance.util.BuildingTestData;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BuildingCreateValidationTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void negativeInsuredValue_failsValidation() {
        BuildingCreateDTO dto = BuildingTestData.validCreateDTO();
        dto.setInsuredValue(new BigDecimal("-1.00"));

        Set<ConstraintViolation<BuildingCreateDTO>> violations = VALIDATOR.validate(dto);

        assertHasViolation(violations, "insuredValue");
    }

    @Test
    void missingCityId_failsValidation() {
        BuildingCreateDTO dto = BuildingTestData.validCreateDTO();
        dto.setCityId(null);

        Set<ConstraintViolation<BuildingCreateDTO>> violations = VALIDATOR.validate(dto);

        assertHasViolation(violations, "cityId");
    }

    @Test
    void missingBuildingType_failsValidation() {
        BuildingCreateDTO dto = BuildingTestData.validCreateDTO();
        dto.setBuildingType(null);

        Set<ConstraintViolation<BuildingCreateDTO>> violations = VALIDATOR.validate(dto);

        assertHasViolation(violations, "buildingType");
    }

    private static <T> void assertHasViolation(Set<ConstraintViolation<T>> violations, String field) {
        assertTrue(
                violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(field)),
                "Expected violation on field: " + field + ", but got: " +
                        violations.stream().map(v -> v.getPropertyPath() + "=" + v.getMessage()).toList()
        );
    }
}
