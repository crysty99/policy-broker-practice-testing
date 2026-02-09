package learning.assignment_insurance.dto.user.broker;

import jakarta.validation.constraints.*;
import learning.assignment_insurance.util.BrokerStatus;
import lombok.Data;

import java.math.BigDecimal;

@Deprecated
@Data
public class BrokerCreateDTO {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @Email
    private String email;

    @NotBlank
    private String brokerCode;

    @NotBlank
    private String brokerName;

    private String brokerPhone;

    @NotNull
    private BrokerStatus brokerStatus;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @DecimalMax(value = "1.0", inclusive = true)
    private BigDecimal brokerCommissionPercentage;
}
