package com.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MonitorTemHumApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonitorTemHumApplication.class, args);
    }

}
