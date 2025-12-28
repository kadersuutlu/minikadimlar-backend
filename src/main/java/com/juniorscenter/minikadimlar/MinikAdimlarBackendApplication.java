package com.juniorscenter.minikadimlar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ComponentScan("com.juniorscenter.minikadimlar")
@EnableScheduling
public class MinikAdimlarBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(MinikAdimlarBackendApplication.class, args);
    }
}
