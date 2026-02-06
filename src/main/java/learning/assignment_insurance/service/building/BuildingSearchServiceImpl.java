package learning.assignment_insurance.service.building;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import learning.assignment_insurance.dto.building.BuildingSearchDTO;
import learning.assignment_insurance.dto.building.BuildingViewDTO;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.geography.City;
import learning.assignment_insurance.model.entity.geography.County;
import learning.assignment_insurance.model.entity.geography.Country;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.repository.BuildingRepository;
import learning.assignment_insurance.service.SearchService;
import learning.assignment_insurance.util.SearchUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BuildingSearchServiceImpl implements SearchService<BuildingSearchDTO> {

    private final BuildingRepository buildingRepository;

    @Autowired
    public BuildingSearchServiceImpl(BuildingRepository buildingRepository) {
        this.buildingRepository = buildingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BuildingViewDTO> search(BuildingSearchDTO dto, Integer page, Integer size, String sort) {
        var pageReq = new SearchUtil().getPageRequest(page, size, sort);
        Page<Building> buildings = buildingRepository.findAll(getSpecification(dto), pageReq);

        List<BuildingViewDTO> dtos = buildings.stream().map(building -> {
            String street = null, number = null, zip = null;
            if (building.getAddress() != null) {
                street = building.getAddress().getStreet();
                number = building.getAddress().getNumber();
                zip = building.getAddress().getZipCode();
            }

            City city = building.getCity();
            Long cityId = city != null ? city.getId() : null;
            String cityName = city != null ? city.getName() : null;

            County county = null;
            if (city != null) {
                county = city.getCounty();
            }
            Long countyId = county != null ? county.getId() : null;
            String countyName = county != null ? county.getName() : null;

            Country country = null;
            if (county != null) {
                country = county.getCountry();
            }
            Long countryId = country != null ? country.getId() : null;
            String countryName = country != null ? country.getName() : null;

            Client owner = building.getOwner();
            Long ownerId = owner != null ? owner.getId() : null;
            String ownerName = owner != null ? owner.getName() : null;

            return new BuildingViewDTO(
                    building.getId(),
                    street,
                    number,
                    zip,
                    building.getConstructionYear(),
                    building.getBuildingType(),
                    building.getNumberOfFloors(),
                    building.getSurfaceArea(),
                    building.getInsuredValue(),
                    cityId,
                    cityName,
                    countyId,
                    countyName,
                    countryId,
                    countryName,
                    ownerId,
                    ownerName
            );
        }).collect(Collectors.toList());

        return new PageImpl<>(dtos, pageReq, buildings.getTotalElements());
    }

    @Override
    public Specification<Building> getSpecification(BuildingSearchDTO dto) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (dto == null) return criteriaBuilder.and(predicates.toArray(new Predicate[0]));

            Join<Building, City> cityJoin = root.join("city", JoinType.LEFT);
            Join<City, County> countyJoin = cityJoin.join("county", JoinType.LEFT);
            Join<County, Country> countryJoin = countyJoin.join("country", JoinType.LEFT);
            Join<Building, Client> ownerJoin = root.join("owner", JoinType.LEFT);

            if (dto.getStreet() != null && !dto.getStreet().isBlank()) {
                String pattern = "%" + dto.getStreet().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("address").get("street")), pattern));
            }

            if (dto.getCityName() != null && !dto.getCityName().isBlank()) {
                String pattern = "%" + dto.getCityName().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(cityJoin.get("name")), pattern));
            }

            if (dto.getCountyName() != null && !dto.getCountyName().isBlank()) {
                String pattern = "%" + dto.getCountyName().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(countyJoin.get("name")), pattern));
            }

            if (dto.getCountryName() != null && !dto.getCountryName().isBlank()) {
                String pattern = "%" + dto.getCountryName().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(countryJoin.get("name")), pattern));
            }

            if (dto.getBuildingType() != null) {
                predicates.add(criteriaBuilder.equal(root.get("buildingType"), dto.getBuildingType()));
            }

            if (dto.getConstructionYearFrom() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("constructionYear"), dto.getConstructionYearFrom()));
            }
            if (dto.getConstructionYearTo() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("constructionYear"), dto.getConstructionYearTo()));
            }

            if (dto.getMinSurfaceArea() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("surfaceArea"), dto.getMinSurfaceArea()));
            }
            if (dto.getMaxSurfaceArea() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("surfaceArea"), dto.getMaxSurfaceArea()));
            }

            if (dto.getMinInsuredValue() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("insuredValue"), dto.getMinInsuredValue()));
            }
            if (dto.getMaxInsuredValue() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("insuredValue"), dto.getMaxInsuredValue()));
            }

            if (dto.getOwnerName() != null && !dto.getOwnerName().isBlank()) {
                String pattern = "%" + dto.getOwnerName().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(ownerJoin.get("name")), pattern));
            }

            assert query != null;
            query.distinct(true);
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
