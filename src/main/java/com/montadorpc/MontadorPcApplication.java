package com.montadorpc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MontadorPcApplication {

    public static void main(String[] args) {
        SpringApplication.run(MontadorPcApplication.class, args);
    }
}
