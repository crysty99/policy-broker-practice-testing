package learning.assignment_insurance.dto.geography;

import lombok.AllArgsConstructor;
import lombok.Data;
@Deprecated
@Data
@AllArgsConstructor
public class CountyDTO {
    private Long id;
    private String name;
    private Long countryId;
}
