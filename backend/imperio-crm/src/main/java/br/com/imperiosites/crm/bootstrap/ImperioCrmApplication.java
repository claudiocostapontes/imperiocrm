package br.com.imperiosites.crm.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "br.com.imperiosites.crm")
@ConfigurationPropertiesScan
@EnableJpaAuditing
@EnableJpaRepositories(basePackages = "br.com.imperiosites.crm.infrastructure.persistence.repository")
@EntityScan(basePackages = "br.com.imperiosites.crm.infrastructure.persistence.entity")
@EnableFeignClients(basePackages = "br.com.imperiosites.crm.infrastructure.integration")
@EnableCaching
@EnableAsync
@EnableScheduling
public class ImperioCrmApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImperioCrmApplication.class, args);
    }
}
