package com.gusgraujo.atsoptimizer.infrastructure.config;

import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Executa repair antes de migrate para corrigir checksum mismatches.
 * Necessário quando uma migration foi aplicada manualmente com SQL diferente
 * do arquivo commitado (ex.: deploy via gcloud run deploy --source .).
 */
@Slf4j
@Configuration
public class FlywayConfig {

    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            log.info("Flyway: executando repair para alinhar checksums antes de migrate");
            flyway.repair();
            flyway.migrate();
        };
    }
}
