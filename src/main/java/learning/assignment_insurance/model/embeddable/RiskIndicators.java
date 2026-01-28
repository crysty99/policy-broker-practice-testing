package learning.assignment_insurance.model.embeddable;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class RiskIndicators {

    private boolean floodZone;
    private boolean earthquakeZone;
}
