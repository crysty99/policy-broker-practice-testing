package learning.assignment_insurance.dto.user.broker;

import learning.assignment_insurance.util.BrokerStatus;
import lombok.Data;

@Data
public class BrokerSearchDTO {
    private String brokerCode;
    private String brokerName;
    private String email;
    private BrokerStatus status;
}
