package com.example.medibot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MedibotApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedibotApplication.class, args);
    }
}
