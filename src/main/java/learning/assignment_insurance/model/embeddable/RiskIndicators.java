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

    public static RiskIndicators toEmbeddable(learning.assignment_insurance.generated.model.RiskIndicators dto) {
        if (dto == null) return null;
        return new RiskIndicators(Boolean.TRUE.equals(dto.getFloodZone()), Boolean.TRUE.equals(dto.getEarthquakeZone()));
    }

    public static learning.assignment_insurance.generated.model.RiskIndicators toDto(RiskIndicators emb) {
        if (emb == null) return null;

        var dto = new learning.assignment_insurance.generated.model.RiskIndicators();
        dto.setFloodZone(emb.isFloodZone());
        dto.setEarthquakeZone(emb.isEarthquakeZone());
        return dto;
    }
}
