package com.dypatil.bfhl;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Entry point for the BFHL REST API application.
 * Enables async processing for large payloads (>10,000 records).
 */
@SpringBootApplication
@EnableAsync
@org.springframework.boot.web.servlet.ServletComponentScan
public class BfhlApplication {

    public static void main(String[] args) {
        SpringApplication.run(BfhlApplication.class, args);
    }
}
