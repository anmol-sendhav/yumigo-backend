package com.yumigo.flyway;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.flywaydb.core.Flyway;

@Component
public class FlywayRepairRunner implements CommandLineRunner {

    @Override
    public void run(String... args) {

        Flyway flyway = Flyway.configure()
                .dataSource(
                        "jdbc:mysql://localhost:3306/yumigo_db",
                        "root",
                        "anmol"
                )
                .load();

        flyway.repair();

        System.out.println("Flyway repair completed.");
    }
}