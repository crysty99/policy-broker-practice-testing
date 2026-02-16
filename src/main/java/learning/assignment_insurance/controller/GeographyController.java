package learning.assignment_insurance.controller;


//import learning.assignment_insurance.dto.geography.CityDTO;
//import learning.assignment_insurance.dto.geography.CountryDTO;
//import learning.assignment_insurance.dto.geography.CountyDTO;
import learning.assignment_insurance.generated.api.GeographyManagementApi;
import learning.assignment_insurance.generated.model.CityDTO;
import learning.assignment_insurance.generated.model.CountryDTO;
import learning.assignment_insurance.generated.model.CountyDTO;
import learning.assignment_insurance.service.geography.GeographyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GeographyController implements GeographyManagementApi {

    private final GeographyService geographyService;

    @Autowired
    public GeographyController(GeographyService geographyService){
        this.geographyService = geographyService;
    }

    @Override
    public ResponseEntity<List<CountryDTO>> getCountries() {
        return ResponseEntity.ok(geographyService.getCountries());
    }

    @Override
    public ResponseEntity<List<CountyDTO>> getCountiesByCountry(Long countryId) {
        return ResponseEntity.ok(geographyService.getCountiesByCountry(countryId));
    }

    @Override
    public ResponseEntity<List<CityDTO>> getCitiesByCounty(Long countyId) {
        return ResponseEntity.ok(geographyService.getCitiesByCounty(countyId));
    }
}
