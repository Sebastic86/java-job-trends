package com.jobtrends;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class JobTrendsApplication {

    public static void main(String[] args) {
        SpringApplication.run(JobTrendsApplication.class, args);
    }
}
