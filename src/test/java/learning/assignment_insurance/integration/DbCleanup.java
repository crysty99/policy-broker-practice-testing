package learning.assignment_insurance.integration;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DbCleanup {

    private final JdbcTemplate jdbc;

    public DbCleanup(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void truncateAll() {
        jdbc.execute("""
            TRUNCATE TABLE
              policies,
              buildings,
              clients,
              users,
              currencies
            RESTART IDENTITY CASCADE
        """);
    }
}