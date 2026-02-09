package learning.assignment_insurance.dto.user.broker;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import learning.assignment_insurance.util.BrokerStatus;
import lombok.Data;

import java.math.BigDecimal;
@Deprecated
@Data
public class BrokerUpdateDTO {

    private String brokerName;

    private String brokerPhone;

    @Email
    private String email;

    private BrokerStatus brokerStatus;

    @DecimalMin(value = "0.0", inclusive = true)
    @DecimalMax(value = "1.0", inclusive = true)
    private BigDecimal brokerCommissionPercentage;
}
