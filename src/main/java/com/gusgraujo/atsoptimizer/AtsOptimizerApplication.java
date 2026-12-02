package com.gusgraujo.atsoptimizer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
@ConfigurationPropertiesScan
public class AtsOptimizerApplication {

    public static void main(String[] args) {
        SpringApplication.run(AtsOptimizerApplication.class, args);
    }

}
