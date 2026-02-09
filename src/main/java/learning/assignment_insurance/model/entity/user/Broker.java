package learning.assignment_insurance.model.entity.user;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.MappedSuperclass;
//import learning.assignment_insurance.util.BrokerStatus;
import learning.assignment_insurance.generated.model.BrokerStatus;
import lombok.Data;

import java.math.BigDecimal;

@MappedSuperclass
@Data
public class Broker {

    @Column(unique = true, length = 50)
    private String brokerCode;

    @Column(length = 200)
    private String brokerName;

    @Column(length = 30)
    private String brokerPhone;

    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    private BrokerStatus brokerStatus;

    @Column(precision = 8, scale = 4)
    private BigDecimal brokerCommissionPercentage; // ex 0.10 = 10%
}
