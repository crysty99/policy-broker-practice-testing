package learning.assignment_insurance.dto.policy;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Deprecated
@Data
public class PolicyCancelDTO {

    @NotNull
    private LocalDate cancellationDate;
    @NotBlank
    private String reason;
}