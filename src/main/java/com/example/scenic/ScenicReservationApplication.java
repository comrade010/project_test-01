package com.example.scenic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ScenicReservationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScenicReservationApplication.class, args);
    }
}
