package com.mysterybox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MysteryBoxApplication {
    public static void main(String[] args) {
        SpringApplication.run(MysteryBoxApplication.class, args);
    }
}
