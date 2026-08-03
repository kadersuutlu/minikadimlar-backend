package com.juniorscenter.minikadimlar.core.configuration;

import org.flywaydb.core.Flyway;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class FlywayRepairConfig implements CommandLineRunner {

    private final Flyway flyway;

    public FlywayRepairConfig(Flyway flyway) {
        this.flyway = flyway;
    }

    @Override
    public void run(String... args) {
        System.out.println("========== FLYWAY REPAIR START ==========");

        flyway.repair();

        System.out.println("========== FLYWAY REPAIR DONE ==========");
    }
}