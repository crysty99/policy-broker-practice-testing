package learning.assignment_insurance.dto.geography;

import lombok.AllArgsConstructor;
import lombok.Data;
@Deprecated
@Data
@AllArgsConstructor
public class CityDTO {
    private Long id;
    private String name;
    private Long countyId;
}
