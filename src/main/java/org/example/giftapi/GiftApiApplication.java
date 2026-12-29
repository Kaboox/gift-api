package org.example.giftapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GiftApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GiftApiApplication.class, args);
    }

}
