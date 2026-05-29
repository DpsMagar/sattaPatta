package com.sattaPatta;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Map;

@SpringBootApplication
public class SattaPattaApplication {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(SattaPattaApplication.class);
        application.setDefaultProperties(Map.of("spring.profiles.default", "loc"));
        application.run(args);
    }
}
