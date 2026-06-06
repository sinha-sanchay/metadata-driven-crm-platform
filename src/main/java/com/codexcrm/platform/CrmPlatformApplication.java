package com.codexcrm.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class CrmPlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(CrmPlatformApplication.class, args);
    }
}
