package com.prepai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PrepAiApplication {
    public static void main(String[] args) {
        SpringApplication.run(PrepAiApplication.class, args);
    }
}
