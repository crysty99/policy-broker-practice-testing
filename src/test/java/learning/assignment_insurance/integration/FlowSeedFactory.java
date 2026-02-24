package learning.assignment_insurance.integration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import learning.assignment_insurance.generated.model.BrokerStatus;
import learning.assignment_insurance.model.entity.geography.City;
import learning.assignment_insurance.model.entity.metadata.Currency;
import learning.assignment_insurance.model.entity.user.User;
import learning.assignment_insurance.util.Roles;

import java.math.BigDecimal;
import java.util.List;

public final class FlowSeedFactory {

    private FlowSeedFactory() {}

    public static class Ctx {
        public City city;
        public Currency eur;
        public User broker;
    }

    public static Ctx seed(EntityManager em) {
        Ctx ctx = new Ctx();

        ctx.city = findCityByNameOrThrow(em, "Cluj-Napoca");

        ctx.eur = findCurrencyByCodeOrCreate(em, "EUR", "Euro", new BigDecimal("5.000000"));

        ctx.broker = new User();
        ctx.broker.setUsername("it-broker");
        ctx.broker.setPassword("{noop}pass");
        ctx.broker.setEmail("it-broker@test.local");
        ctx.broker.getRoles().add(Roles.ROLE_BROKER);
        ctx.broker.setBrokerStatus(BrokerStatus.ACTIVE);
        ctx.broker.setBrokerCode("BRK-IT");
        ctx.broker.setBrokerName("IT Broker");
        em.persist(ctx.broker);

        em.flush();
        return ctx;
    }

    private static Currency findCurrencyByCodeOrCreate(EntityManager em, String code, String name, BigDecimal rate) {
        List<Currency> existing = em.createQuery("select c from Currency c where c.code = :code", Currency.class)
                .setParameter("code", code)
                .getResultList();
        if (!existing.isEmpty()) return existing.get(0);

        Currency c = new Currency();
        c.setCode(code);
        c.setName(name);
        c.setExchangeRateToBase(rate);
        c.setActive(true);
        em.persist(c);
        return c;
    }

    private static City findCityByNameOrThrow(EntityManager em, String name) {
        TypedQuery<City> q = em.createQuery("select c from City c where c.name = :name", City.class);
        q.setParameter("name", name);
        List<City> list = q.getResultList();

        if (list.isEmpty()) {
            throw new IllegalStateException(
                    "City with name '" + name + "' not found in test DB. Pre-load geography before tests."
            );
        }
        if (list.size() == 1) return list.get(0);

        return list.get(0);
    }
}
