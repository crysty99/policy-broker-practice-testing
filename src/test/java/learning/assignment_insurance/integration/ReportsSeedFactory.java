package learning.assignment_insurance.integration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.generated.model.ClientType;
import learning.assignment_insurance.generated.model.PolicyStatus;
import learning.assignment_insurance.model.embeddable.RiskIndicators;
import learning.assignment_insurance.model.entity.*;
import learning.assignment_insurance.model.entity.geography.City;
import learning.assignment_insurance.model.entity.metadata.Currency;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.util.Roles;
//import learning.assignment_insurance.util.PolicyStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class ReportsSeedFactory {

    private ReportsSeedFactory() {
    }

    public static class Ctx {
        public City clujNapoca;
        public City galati;
        public City brasov;

        public Client client;

        public User broker1;
        public User broker2;

        public Currency eur;
        public Currency usd;

        public Building bCluj1;
        public Building bCluj2;
        public Building bGalati;
        public Building bBrasovOffice;
    }

    public static Ctx seedReportingGraph(EntityManager em) {
        Ctx ctx = new Ctx();

        ctx.clujNapoca = findCityByNameOrThrow(em, "Cluj-Napoca");
        ctx.galati = findCityByNameOrThrow(em, "Galati");
        ctx.brasov = findCityByNameOrThrow(em, "Brasov");

        // ---- Client
        ctx.client = new Client();
        ctx.client.setType(ClientType.INDIVIDUAL);
        ctx.client.setName("Client1");
        ctx.client.setIdentificationNumber("ID-TEST-0001");
        em.persist(ctx.client);

        // ---- Brokers
        ctx.broker1 = new User();
        ctx.broker1.setUsername("broker1");
        ctx.broker1.setPassword("{noop}pass");
        ctx.broker1.setEmail("broker1@test.local");
        ctx.broker1.getRoles().add(Roles.ROLE_BROKER);
        ctx.broker1.setBrokerCode("BRK-01");
        ctx.broker1.setBrokerName("Broker One");
        em.persist(ctx.broker1);

        ctx.broker2 = new User();
        ctx.broker2.setUsername("broker2");
        ctx.broker2.setPassword("{noop}pass");
        ctx.broker2.setEmail("broker2@test.local");
        ctx.broker2.getRoles().add(Roles.ROLE_BROKER);
        ctx.broker2.setBrokerCode("BRK-02");
        ctx.broker2.setBrokerName("Broker Two");
        em.persist(ctx.broker2);

        // ---- Currencies
        ctx.eur = new Currency();
        ctx.eur.setCode("EUR");
        ctx.eur.setName("Euro");
        ctx.eur.setExchangeRateToBase(new BigDecimal("5.000000"));
        ctx.eur.setActive(true);
        em.persist(ctx.eur);

        ctx.usd = new Currency();
        ctx.usd.setCode("USD");
        ctx.usd.setName("US Dollar");
        ctx.usd.setExchangeRateToBase(new BigDecimal("4.000000"));
        ctx.usd.setActive(true);
        em.persist(ctx.usd);

        // ---- Buildings
        ctx.bCluj1 = building(em, ctx.client, ctx.clujNapoca, BuildingType.RESIDENTIAL);
        ctx.bCluj2 = building(em, ctx.client, ctx.clujNapoca, BuildingType.RESIDENTIAL);
        ctx.bGalati = building(em, ctx.client, ctx.galati, BuildingType.RESIDENTIAL);
        ctx.bBrasovOffice = building(em, ctx.client, ctx.brasov, BuildingType.OFFICE);

        return ctx;
    }

    public static Policy policy(EntityManager em, Ctx ctx,
                                String policyNumber,
                                Building building,
                                User broker,
                                Currency currency,
                                PolicyStatus status,
                                LocalDate startDate,
                                String premium) {

        Policy p = new Policy();
        p.setPolicyNumber(policyNumber);
        p.setClient(ctx.client);
        p.setBuilding(building);
        p.setBroker(broker);
        p.setCurrency(currency);
        p.setStatus(status);
        p.setStartDate(startDate);
        p.setEndDate(startDate.plusYears(1));
        p.setBasePremium(new BigDecimal(premium));
        p.setFinalPremium(new BigDecimal(premium));
        em.persist(p);
        return p;
    }

    private static Building building(EntityManager em, Client owner, City city, BuildingType type) {
        Building b = new Building();
        b.setOwner(owner);
        b.setCity(city);
        b.setBuildingType(type);
        b.setRiskIndicators(new RiskIndicators(false, false));
        em.persist(b);
        return b;
    }

    private static City findCityByNameOrThrow(EntityManager em, String name) {
        Map<String, String> preferredCountyByCity = Map.of(
                "Galati", "Galati",
                "Cluj-Napoca", "Cluj",
                "Brasov", "Brasov"
        );

        TypedQuery<City> q = em.createQuery("select c from City c where c.name = :name", City.class);
        q.setParameter("name", name);
        List<City> list = q.getResultList();

        if (list.isEmpty()) {
            throw new IllegalStateException(
                    "City with name '" + name + "' not found in test DB. " +
                            "Please pre-load geography (countries/counties/cities) before running integration tests. "
            );
        }
        if (list.size() == 1) {
            return list.get(0);
        }

        String preferredCounty = preferredCountyByCity.get(name);
        if (preferredCounty != null) {
            for (City c : list) {
                if (c.getCounty() != null && preferredCounty.equals(c.getCounty().getName())) {
                    return c;
                }
            }
        }

        System.err.printf("WARN: multiple cities found for name='%s' (count=%d). Using first match id=%s, county=%s.%n",
                name, list.size(), list.get(0).getId(),
                list.get(0).getCounty() == null ? "<no-county>" : list.get(0).getCounty().getName());

        return list.get(0);
    }
}
