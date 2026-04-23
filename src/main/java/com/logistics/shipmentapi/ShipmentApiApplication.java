package com.logistics.shipmentapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ShipmentApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShipmentApiApplication.class, args);
    }
}
