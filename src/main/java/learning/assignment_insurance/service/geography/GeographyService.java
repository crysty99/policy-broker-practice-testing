package learning.assignment_insurance.service.geography;

//import learning.assignment_insurance.dto.geography.CityDTO;
//import learning.assignment_insurance.dto.geography.CountryDTO;
//import learning.assignment_insurance.dto.geography.CountyDTO;
import learning.assignment_insurance.generated.model.CityDTO;
import learning.assignment_insurance.generated.model.CountryDTO;
import learning.assignment_insurance.generated.model.CountyDTO;
import learning.assignment_insurance.repository.CityRepository;
import learning.assignment_insurance.repository.CountyRepository;
import learning.assignment_insurance.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GeographyService {

    private final CountryRepository countryRepository;
    private final CountyRepository countyRepository;
    private final CityRepository cityRepository;

    public List<CountryDTO> getCountries() {
        return countryRepository.findAllByOrderByNameAsc().stream()
                .map(c -> new CountryDTO(c.getId(), c.getName()))
                .toList();
    }

    public List<CountyDTO> getCountiesByCountry(Long countryId) {
        return countyRepository.findByCountryIdOrderByNameAsc(countryId).stream()
                .map(c -> new CountyDTO(
                        c.getId(),
                        c.getName(),
                        c.getCountry().getId()
                ))
                .toList();
    }

    public List<CityDTO> getCitiesByCounty(Long countyId) {
        return cityRepository.findByCountyIdOrderByNameAsc(countyId).stream()
                .map(c -> new CityDTO(
                        c.getId(),
                        c.getName(),
                        c.getCounty().getId()
                ))
                .toList();
    }
}
