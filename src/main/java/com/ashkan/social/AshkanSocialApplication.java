package com.ashkan.social;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AshkanSocialApplication {
    public static void main(String[] args) {
        SpringApplication.run(AshkanSocialApplication.class, args);
    }
}
