package learning.assignment_insurance.service.geography;

import learning.assignment_insurance.model.entity.Geography;
import learning.assignment_insurance.repository.GeographyRepository;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GeographyServiceImpl implements GeographyService{

    private final GeographyRepository geographyRepository;

    @Autowired
    public GeographyServiceImpl(GeographyRepository geographyRepository) {
        this.geographyRepository = geographyRepository;
    }

    public Geography createGeography(Geography geography) {
        throw new NotImplementedException();
    }

    public Geography updateGeography(Long id, Geography geography) {
        throw new NotImplementedException();
    }

    public void deleteGeography(Long id) {
        throw new NotImplementedException();
    }

    public Geography getGeography(Long id) {
        throw new NotImplementedException();
    }
}
