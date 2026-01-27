package learning.assignment_insurance.controller;


import learning.assignment_insurance.dto.geography.CityDTO;
import learning.assignment_insurance.dto.geography.CountryDTO;
import learning.assignment_insurance.dto.geography.CountyDTO;
import learning.assignment_insurance.service.geography.GeographyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class GeographyController {

    private final GeographyService geographyService;

    @Autowired
    public GeographyController(GeographyService geographyService){
        this.geographyService = geographyService;
    }

    @GetMapping("/getCountries")
    public ResponseEntity<List<CountryDTO>> getCountries() {
        return ResponseEntity.ok(geographyService.getCountries());
    }

    @GetMapping("/getCountiesByCountry")
    public ResponseEntity<List<CountyDTO>> getCounties(@RequestParam Long countryId) {
        return ResponseEntity.ok(geographyService.getCountiesByCountry(countryId));
    }

    @GetMapping("/getCitiesByCounty")
    public ResponseEntity<List<CityDTO>> getCities(@RequestParam Long countyId) {
        return ResponseEntity.ok(geographyService.getCitiesByCounty(countyId));
    }
}
