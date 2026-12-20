package com.marcelo.vigia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VigiaApplication {

    public static void main(String[] args) {
        SpringApplication.run(VigiaApplication.class, args);
    }

}
