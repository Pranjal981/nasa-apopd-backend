package com.nasa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class NasaApodBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(NasaApodBackendApplication.class, args);
    }
}
