package com.example.legacy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Legacy application entry point.
 * The FastExcel dependency has been migrated to Apache Fesod
 * (`org.apache.fesod.sheet` namespace).
 *
 * <p>Migration guide: https://github.com/apache/fesod
 */
@SpringBootApplication
public class LegacyApplication {

    public static void main(String[] args) {
        SpringApplication.run(LegacyApplication.class, args);
    }
}