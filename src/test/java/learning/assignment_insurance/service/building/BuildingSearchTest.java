package learning.assignment_insurance.service.building;

import learning.assignment_insurance.dto.building.BuildingSearchDTO;
import learning.assignment_insurance.dto.building.BuildingViewDTO;
import learning.assignment_insurance.model.embeddable.Address;
import learning.assignment_insurance.model.entity.*;
import learning.assignment_insurance.model.entity.geography.City;
import learning.assignment_insurance.model.entity.geography.Country;
import learning.assignment_insurance.model.entity.geography.County;
import learning.assignment_insurance.repository.BuildingRepository;
import learning.assignment_insurance.util.BuildingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class BuildingSearchTest {

    @Mock
    private BuildingRepository buildingRepository;

    @InjectMocks
    private BuildingSearchServiceImpl buildingSearchService;

    private Building createBuildingEntity() {
        Country country = new Country();
        country.setId(1L);
        country.setName("Romania");

        County county = new County();
        county.setId(2L);
        county.setName("Cluj");
        county.setCountry(country);

        City city = new City();
        city.setId(3L);
        city.setName("Cluj-Napoca");
        city.setCounty(county);

        Client owner = new Client();
        owner.setId(4L);
        owner.setName("Client Test");

        Address address = new Address();
        address.setStreet("Street Test");
        address.setNumber("10");
        address.setZipCode("400000");

        Building b = new Building();
        b.setId(100L);
        b.setOwner(owner);
        b.setCity(city);
        b.setAddress(address);
        b.setConstructionYear(2005);
        b.setBuildingType(BuildingType.RESIDENTIAL);
        b.setNumberOfFloors(3);
        b.setSurfaceArea(120.5);
        b.setInsuredValue(new BigDecimal("123456.78"));

        return b;
    }

    @Test
    void search_mapsEntityToDto_andKeepsPagination() {
        // given
        Building building = createBuildingEntity();
        int page = 0;
        int size = 10;
        String sort = "[]";

        Page<Building> pageResult = new PageImpl<>(
                List.of(building),
                PageRequest.of(page, size),
                1
        );

        when(buildingRepository.findAll(Mockito.<Specification<Building>>any(), any(Pageable.class)))
                .thenReturn(pageResult);

        BuildingSearchDTO dto = new BuildingSearchDTO(); // no filters

        // when
        Page<BuildingViewDTO> result = buildingSearchService.search(dto, page, size, sort);

        // then
        verify(buildingRepository).findAll(Mockito.<Specification<Building>>any(), any(Pageable.class));
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());

        BuildingViewDTO view = result.getContent().get(0);
        assertEquals(100L, view.getId());
        assertEquals("Street Test", view.getStreet());
        assertEquals("10", view.getNumber());
        assertEquals("400000", view.getZipCode());
        assertEquals(2005, view.getConstructionYear());
        assertEquals(BuildingType.RESIDENTIAL, view.getBuildingType());
        assertEquals(3, view.getNumberOfFloors());
        assertEquals(120.5, view.getSurfaceArea());
        assertEquals(new BigDecimal("123456.78"), view.getInsuredValue());

        assertEquals(3L, view.getCityId());
        assertEquals("Cluj-Napoca", view.getCityName());
        assertEquals(2L, view.getCountyId());
        assertEquals("Cluj", view.getCountyName());
        assertEquals(1L, view.getCountryId());
        assertEquals("Romania", view.getCountryName());
        assertEquals(4L, view.getOwnerId());
        assertEquals("Client Test", view.getOwnerName());

        // paginate info
        assertEquals(page, result.getNumber());
        assertEquals(size, result.getSize());
    }

    @Test
    void search_usesCorrectPageAndSize() {
        // given
        Building building = createBuildingEntity();
        int page = 2;
        int size = 5;
        String sort = "[]";

        Page<Building> pageResult = new PageImpl<>(
                List.of(building),
                PageRequest.of(page, size),
                30
        );

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        when(buildingRepository.findAll(Mockito.<Specification<Building>>any(), any(Pageable.class)))
                .thenReturn(pageResult);

        BuildingSearchDTO dto = new BuildingSearchDTO();

        // when
        Page<BuildingViewDTO> result = buildingSearchService.search(dto, page, size, sort);

        // then
        verify(buildingRepository).findAll(Mockito.<Specification<Building>>any(), pageableCaptor.capture());
        Pageable usedPageable = pageableCaptor.getValue();

        assertEquals(page, usedPageable.getPageNumber());
        assertEquals(size, usedPageable.getPageSize());

        assertEquals(Sort.unsorted(), usedPageable.getSort());
    }


}