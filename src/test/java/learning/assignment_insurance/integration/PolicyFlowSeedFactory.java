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
import java.util.Map;

public final class PolicyFlowSeedFactory {

    private PolicyFlowSeedFactory() {}

    public static class Ctx {
        public City city;
        public User brokerActive;
        public User broker2ToDeactivate;
        public Currency currencyRon;
    }

    public static Ctx seed(EntityManager em) {
        Ctx ctx = new Ctx();

        ctx.city = findCityByNameOrThrow(em, "Galati");
        ctx.currencyRon = findCurrencyByCodeOrCreate(em, "RON", "Romanian Leu", BigDecimal.ONE);

        ctx.brokerActive = findOrCreateBroker(em,
                "broker1",
                BrokerStatus.ACTIVE,
                "BRK-01",
                "Broker One"
        );

        ctx.broker2ToDeactivate = findOrCreateBroker(em,
                "broker2",
                BrokerStatus.ACTIVE,
                "BRK-02",
                "Broker Two"
        );

        return ctx;
    }

    private static City findCityByNameOrThrow(EntityManager em, String name) {
        Map<String, String> preferredCountyByCity = Map.of(
                "Alba Iulia", "Alba",
                "Cluj-Napoca", "Cluj",
                "Galati", "Galati",
                "Brasov", "Brasov"
        );

        TypedQuery<City> q = em.createQuery("select c from City c where c.name = :name", City.class);
        q.setParameter("name", name);
        List<City> list = q.getResultList();

        if (list.isEmpty()) {
            throw new IllegalStateException(
                    "City with name '" + name + "' not found in test DB. " +
                    "Please pre-load geography (countries/counties/cities) before running integration tests."
            );
        }
        if (list.size() == 1) return list.get(0);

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

    private static Currency findCurrencyByCodeOrCreate(EntityManager em, String code, String name, BigDecimal rateToBase) {
        List<Currency> list = em.createQuery(
                        "select c from Currency c where lower(c.code) = lower(:code)",
                        Currency.class
                )
                .setParameter("code", code)
                .getResultList();

        if (!list.isEmpty()) return list.get(0);

        Currency c = new Currency();
        c.setCode(code);
        c.setName(name);
        c.setExchangeRateToBase(rateToBase);
        c.setActive(true);
        em.persist(c);
        return c;
    }

    private static User findOrCreateBroker(EntityManager em, String username, BrokerStatus status, String brokerCode, String brokerName) {
        List<User> list = em.createQuery(
                        "select u from User u where u.username = :username",
                        User.class
                )
                .setParameter("username", username)
                .getResultList();

        User u = list.isEmpty() ? null : list.get(0);

        if (u == null) {
            u = new User();
            u.setUsername(username);
            u.setPassword("{noop}pass");
            u.setEmail(username + "@test.local");
            u.getRoles().add(Roles.ROLE_BROKER);
            u.setBrokerCode(brokerCode);
            u.setBrokerName(brokerName);
            u.setBrokerStatus(status);
            em.persist(u);
        }
        return u;
    }
}
