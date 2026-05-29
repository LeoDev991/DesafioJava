package com.smartbudget;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class SmartBudgetAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartBudgetAssistantApplication.class, args);
    }
}
