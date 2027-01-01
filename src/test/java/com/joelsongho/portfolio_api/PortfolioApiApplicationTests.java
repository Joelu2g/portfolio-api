package com.joelsongho.portfolio_api;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class PortfolioApiApplicationTests {

    @Autowired
    private Flyway flyway;

    @Test
    void contextLoadsAndValidatesFlywayMigrations() {
        MigrationInfo[] applied = flyway.info().applied();
        assertThat(applied).isNotEmpty();
        assertThat(applied)
                .extracting(info -> info.getVersion().getVersion())
                .contains("1", "2", "3");
    }
}
