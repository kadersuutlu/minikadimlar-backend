package com.juniorscenter.minikadimlar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("com.juniorscenter.minikadimlar")
public class MinikAdimlarBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(MinikAdimlarBackendApplication.class, args);
    }
}
