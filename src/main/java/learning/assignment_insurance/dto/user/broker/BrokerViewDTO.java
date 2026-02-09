package learning.assignment_insurance.dto.user.broker;

import learning.assignment_insurance.util.BrokerStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
@Deprecated
@Data
@AllArgsConstructor
public class BrokerViewDTO {
    private Long id;
    private String username;
    private String email;
    private String brokerCode;
    private String brokerName;
    private String brokerPhone;
    private BrokerStatus brokerStatus;
    private BigDecimal brokerCommissionPercentage;
}
