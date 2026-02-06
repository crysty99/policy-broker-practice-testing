package learning.assignment_insurance.service.geography;

import learning.assignment_insurance.model.entity.geography.City;
import learning.assignment_insurance.model.entity.geography.County;
import learning.assignment_insurance.model.entity.geography.Country;
import learning.assignment_insurance.repository.CityRepository;
import learning.assignment_insurance.repository.CountyRepository;
import learning.assignment_insurance.repository.CountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GeographyImportService {

    private final CountryRepository countryRepository;
    private final CountyRepository countyRepository;
    private final CityRepository cityRepository;


    @Transactional
    public void importIfEmpty(InputStream inputStream) throws Exception {
        if (countryRepository.count() > 0) {
            return;
        }

        Map<String, Country> countryCache = new HashMap<>();
        Map<String, County> countyCache = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) { // header
                    firstLine = false;
                    continue;
                }
                if (line.isBlank()) continue;

                String[] tokens = line.split(",", -1);
                if (tokens.length < 3) {
                    throw new IllegalArgumentException("Invalid CSV line: " + line);
                }

                String cityName    = tokens[0].trim();
                String countyName  = tokens[1].trim();
                String countryName = tokens[2].trim();

                if (cityName.isEmpty() || countyName.isEmpty() || countryName.isEmpty()) {
                    throw new IllegalArgumentException("Empty values not allowed: " + line);
                }

                // Country
                Country country = countryCache.get(countryName.toLowerCase());
                if (country == null) {
                    country = countryRepository.findByNameIgnoreCase(countryName)
                            .orElseGet(() -> {
                                Country newCountry = new Country();
                                newCountry.setName(countryName);
                                return countryRepository.save(newCountry);
                            });
                    countryCache.put(countryName.toLowerCase(), country);
                }

                // County
                String countyKey = country.getId() + "|" + countyName.toLowerCase();
                County county = countyCache.get(countyKey);
                if (county == null) {
                    Country finalCountry = country;
                    county = countyRepository.findByNameIgnoreCaseAndCountryId(countyName, country.getId())
                            .orElseGet(() -> {
                                County newCounty = new County();
                                newCounty.setName(countyName);
                                newCounty.setCountry(finalCountry);
                                return countyRepository.save(newCounty);
                            });
                    countyCache.put(countyKey, county);
                }

                // City
                County finalCounty = county;
                cityRepository.findByNameIgnoreCaseAndCountyId(cityName, county.getId())
                        .orElseGet(() -> {
                            City newCity = new City();
                            newCity.setName(cityName);
                            newCity.setCounty(finalCounty);
                            return cityRepository.save(newCity);
                        });
            }
        }
    }
}