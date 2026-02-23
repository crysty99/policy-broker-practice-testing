package learning.assignment_insurance.repository;

import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.generated.model.PolicyStatus;
import learning.assignment_insurance.model.entity.Policy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PolicyRepository extends JpaRepository<Policy, Long>, JpaSpecificationExecutor<Policy> {

    Optional<Policy> findByPolicyNumber(String policyNumber);

    Page<Policy> findByClientId(Long clientId, Pageable pageable);

    Page<Policy> findByBrokerId(Long brokerId, Pageable pageable);

    Page<Policy> findByStatus(PolicyStatus status, Pageable pageable);

    Page<Policy> findByClientIdAndStatus(Long clientId, PolicyStatus status, Pageable pageable);

    Page<Policy> findByBrokerIdAndStatus(Long brokerId, PolicyStatus status, Pageable pageable);

    boolean existsByPolicyNumber(String policyNumber);

    boolean existsByCurrencyIdAndStatus(Long currencyId, PolicyStatus status);

    interface CountryRow {
        Long getCountryId();

        String getCountryName();

        String getCurrency();

        Long getPolicyCount();

        BigDecimal getTotalFinalPremium();

        BigDecimal getTotalFinalPremiumInBaseCurrency();
    }

    interface CountyRow {
        Long getCountryId();

        String getCountryName();

        Long getCountyId();

        String getCountyName();

        String getCurrency();

        Long getPolicyCount();

        BigDecimal getTotalFinalPremium();

        BigDecimal getTotalFinalPremiumInBaseCurrency();
    }

    interface CityRow {
        Long getCountryId();

        String getCountryName();

        Long getCountyId();

        String getCountyName();

        Long getCityId();

        String getCityName();

        String getCurrency();

        Long getPolicyCount();

        BigDecimal getTotalFinalPremium();

        BigDecimal getTotalFinalPremiumInBaseCurrency();
    }

    interface BrokerRow {
        Long getBrokerId();

        String getBrokerCode();

        String getBrokerName();

        String getCurrency();

        Long getPolicyCount();

        BigDecimal getTotalFinalPremium();

        BigDecimal getTotalFinalPremiumInBaseCurrency();

        String getUsername();
    }

    @Query("""
                select
                  co.id as countryId,
                  co.name as countryName,
                  cur.code as currency,
                  count(p.id) as policyCount,
                  coalesce(sum(p.finalPremium), 0) as totalFinalPremium,
                  (coalesce(sum(p.finalPremium), 0) * cur.exchangeRateToBase) as totalFinalPremiumInBaseCurrency
                from Policy p
                join p.currency cur
                join p.building b
                join b.city ci
                join ci.county cnt
                join cnt.country co
                where p.startDate >= coalesce(:from, p.startDate)
                  and p.startDate <= coalesce(:to, p.startDate)
                  and p.status = coalesce(:status, p.status)
                  and cur.code = coalesce(:currency, cur.code)
                  and b.buildingType = coalesce(:buildingType, b.buildingType)
                group by co.id, co.name, cur.code, cur.exchangeRateToBase
                order by co.name asc, cur.code asc
            """)
    List<CountryRow> reportByCountry(@Param("from") LocalDate from,
                                     @Param("to") LocalDate to,
                                     @Param("status") PolicyStatus status,
                                     @Param("currency") String currency,
                                     @Param("buildingType") BuildingType buildingType);

    @Query("""
                select
                  co.id as countryId,
                  co.name as countryName,
                  cnt.id as countyId,
                  cnt.name as countyName,
                  cur.code as currency,
                  count(p.id) as policyCount,
                  coalesce(sum(p.finalPremium), 0) as totalFinalPremium,
                  (coalesce(sum(p.finalPremium), 0) * cur.exchangeRateToBase) as totalFinalPremiumInBaseCurrency
                from Policy p
                join p.currency cur
                join p.building b
                join b.city ci
                join ci.county cnt
                join cnt.country co
                where p.startDate >= coalesce(:from, p.startDate)
                  and p.startDate <= coalesce(:to, p.startDate)
                  and p.status = coalesce(:status, p.status)
                  and cur.code = coalesce(:currency, cur.code)
                  and b.buildingType = coalesce(:buildingType, b.buildingType)
                group by co.id, co.name, cnt.id, cnt.name, cur.code, cur.exchangeRateToBase
                order by co.name asc, cnt.name asc, cur.code asc
            """)
    List<CountyRow> reportByCounty(@Param("from") LocalDate from,
                                   @Param("to") LocalDate to,
                                   @Param("status") PolicyStatus status,
                                   @Param("currency") String currency,
                                   @Param("buildingType") BuildingType buildingType);

    @Query("""
                select
                  co.id as countryId,
                  co.name as countryName,
                  cnt.id as countyId,
                  cnt.name as countyName,
                  ci.id as cityId,
                  ci.name as cityName,
                  cur.code as currency,
                  count(p.id) as policyCount,
                  coalesce(sum(p.finalPremium), 0) as totalFinalPremium,
                  (coalesce(sum(p.finalPremium), 0) * cur.exchangeRateToBase) as totalFinalPremiumInBaseCurrency
                from Policy p
                join p.currency cur
                join p.building b
                join b.city ci
                join ci.county cnt
                join cnt.country co
                where p.startDate >= coalesce(:from, p.startDate)
                  and p.startDate <= coalesce(:to, p.startDate)
                  and p.status = coalesce(:status, p.status)
                  and cur.code = coalesce(:currency, cur.code)
                  and b.buildingType = coalesce(:buildingType, b.buildingType)
                group by co.id, co.name, cnt.id, cnt.name, ci.id, ci.name, cur.code, cur.exchangeRateToBase
                order by co.name asc, cnt.name asc, ci.name asc, cur.code asc
            """)
    List<CityRow> reportByCity(@Param("from") LocalDate from,
                               @Param("to") LocalDate to,
                               @Param("status") PolicyStatus status,
                               @Param("currency") String currency,
                               @Param("buildingType") BuildingType buildingType);

    @Query("""
                select
                  u.id as brokerId,
                  u.brokerCode as brokerCode,
                  u.brokerName as brokerName,
                  u.username as username,
                  cur.code as currency,
                  count(p.id) as policyCount,
                  coalesce(sum(p.finalPremium), 0) as totalFinalPremium,
                  (coalesce(sum(p.finalPremium), 0) * cur.exchangeRateToBase) as totalFinalPremiumInBaseCurrency
                from Policy p
                join p.currency cur
                join p.broker u
                join p.building b
                where p.startDate >= coalesce(:from, p.startDate)
                  and p.startDate <= coalesce(:to, p.startDate)
                  and p.status = coalesce(:status, p.status)
                  and cur.code = coalesce(:currency, cur.code)
                  and b.buildingType = coalesce(:buildingType, b.buildingType)
                group by u.id, u.brokerCode, u.brokerName, u.username, cur.code, cur.exchangeRateToBase
                order by u.brokerName asc, cur.code asc
            """)
    List<BrokerRow> reportByBroker(@Param("from") LocalDate from,
                                   @Param("to") LocalDate to,
                                   @Param("status") PolicyStatus status,
                                   @Param("currency") String currency,
                                   @Param("buildingType") BuildingType buildingType);
}