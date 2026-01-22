package learning.assignment_insurance.service.geography;

import learning.assignment_insurance.model.entity.Geography;

public interface GeographyService {

    Geography createGeography(Geography geography);
    Geography updateGeography(Long id, Geography geography);
    void deleteGeography(Long id);
    Geography getGeography(Long id);
}
