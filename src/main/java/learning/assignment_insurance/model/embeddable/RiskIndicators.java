package learning.assignment_insurance.model.embeddable;

import jakarta.persistence.Embeddable;
import lombok.Data;

@Data
@Embeddable
public class RiskIndicators {

    private boolean floodZone;
    private boolean earthquakeZone;
}
