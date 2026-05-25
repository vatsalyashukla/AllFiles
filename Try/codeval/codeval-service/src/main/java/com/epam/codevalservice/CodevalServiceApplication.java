package com.epam.codevalservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class CodevalServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodevalServiceApplication.class, args);
    }

}
