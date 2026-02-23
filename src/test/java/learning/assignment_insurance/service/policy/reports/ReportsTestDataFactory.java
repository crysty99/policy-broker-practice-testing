package learning.assignment_insurance.service.policy.reports;

import learning.assignment_insurance.generated.model.BuildingType;
import learning.assignment_insurance.generated.model.ClientType;
import learning.assignment_insurance.generated.model.PolicyStatus;
import learning.assignment_insurance.model.embeddable.RiskIndicators;
import learning.assignment_insurance.model.entity.Building;
import learning.assignment_insurance.model.entity.Client;
import learning.assignment_insurance.model.entity.Policy;
import learning.assignment_insurance.model.entity.geography.City;
import learning.assignment_insurance.model.entity.geography.Country;
import learning.assignment_insurance.model.entity.geography.County;
import learning.assignment_insurance.model.entity.metadata.Currency;
import learning.assignment_insurance.model.entity.user.User;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReportsTestDataFactory {

    public static class Context {
        public Country ro;
        public Country de;

        public County cluj;
        public County bavaria;

        public City clujNapoca;
        public City munich;

        public Building roResidential1;
        public Building roResidential2;
        public Building deOffice;

        public Currency eur;
        public Currency usd;

        public Client client;
        public User broker;
    }

    public static Context createFullGraph(TestEntityManager em) {
        Context ctx = new Context();

        ctx.client = new Client();
//        ctx.client.setId(12L);
        ctx.client.setName("Client1");
        ctx.client.setType(ClientType.COMPANY);
        ctx.client.setIdentificationNumber("123456789");
        em.persist(ctx.client);

        ctx.broker = new User();
//        ctx.broker.setId(13L);
        ctx.broker.setEmail("test@test.com");
        ctx.broker.setPassword("password");
        ctx.broker.setBrokerCode("BRK-01");
        ctx.broker.setBrokerName("Broker One");
        ctx.broker.setUsername("broker1");
        em.persist(ctx.broker);

        ctx.ro = new Country();
//        ctx.ro.setId(1L);
        ctx.ro.setName("Romania");
        em.persist(ctx.ro);

        ctx.de = new Country();
//        ctx.de.setId(2L);
        ctx.de.setName("Germany");
        em.persist(ctx.de);

        ctx.cluj = new County();
//        ctx.cluj.setId(3L);
        ctx.cluj.setName("Cluj");
        ctx.cluj.setCountry(ctx.ro);
        em.persist(ctx.cluj);

        ctx.bavaria = new County();
//        ctx.bavaria.setId(4L);
        ctx.bavaria.setName("Bavaria");
        ctx.bavaria.setCountry(ctx.de);
        em.persist(ctx.bavaria);

        ctx.clujNapoca = new City();
//        ctx.clujNapoca.setId(5L);
        ctx.clujNapoca.setName("Cluj-Napoca");
        ctx.clujNapoca.setCounty(ctx.cluj);
        em.persist(ctx.clujNapoca);

        ctx.munich = new City();
//        ctx.munich.setId(6L);
        ctx.munich.setName("Munich");
        ctx.munich.setCounty(ctx.bavaria);
        em.persist(ctx.munich);

        ctx.roResidential1 = new Building();
//        ctx.roResidential1.setId(7L);
        ctx.roResidential1.setOwner(ctx.client);
        ctx.roResidential1.setCity(ctx.clujNapoca);
        ctx.roResidential1.setBuildingType(BuildingType.RESIDENTIAL);
        ctx.roResidential1.setRiskIndicators(new RiskIndicators(true, true));
        em.persist(ctx.roResidential1);

        ctx.roResidential2 = new Building();
//        ctx.roResidential2.setId(8L);
        ctx.roResidential2.setOwner(ctx.client);
        ctx.roResidential2.setCity(ctx.clujNapoca);
        ctx.roResidential2.setBuildingType(BuildingType.RESIDENTIAL);
        ctx.roResidential2.setRiskIndicators(new RiskIndicators(true, true));
        em.persist(ctx.roResidential2);

        ctx.deOffice = new Building();
//        ctx.deOffice.setId(9L);
        ctx.deOffice.setOwner(ctx.client);
        ctx.deOffice.setCity(ctx.munich);
        ctx.deOffice.setBuildingType(BuildingType.OFFICE);
        ctx.deOffice.setRiskIndicators(new RiskIndicators(true, true));
        em.persist(ctx.deOffice);

        ctx.eur = new Currency();
//        ctx.eur.setId(10L);
        ctx.eur.setName("EUR");
        ctx.eur.setCode("EUR");
        ctx.eur.setExchangeRateToBase(new BigDecimal("5.0000"));
        em.persist(ctx.eur);

        ctx.usd = new Currency();
//        ctx.usd.setId(11L);
        ctx.usd.setName("USD");
        ctx.usd.setCode("USD");
        ctx.usd.setExchangeRateToBase(new BigDecimal("4.0000"));
        em.persist(ctx.usd);

        return ctx;
    }

    public static void persistPolicy(
            TestEntityManager em,
            Context ctx,
            String policyNumber,
            Building building,
            Currency currency,
            PolicyStatus status,
            String premium,
            String startDate
    ) {
        Policy p = new Policy();
        p.setPolicyNumber(policyNumber);
        p.setClient(ctx.client);
        p.setBroker(ctx.broker);
        p.setBuilding(building);
        p.setCurrency(currency);
        p.setStatus(status);
        p.setStartDate(LocalDate.parse(startDate));
        p.setEndDate(LocalDate.parse(startDate).plusYears(1));
        p.setBasePremium(new BigDecimal(premium));
        p.setFinalPremium(new BigDecimal(premium));
        em.persist(p);
    }
}