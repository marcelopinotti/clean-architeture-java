package com.marcelo.vigia;

import org.springframework.boot.SpringApplication;

public class TestVigiaApplication {

    public static void main(String[] args) {
        SpringApplication.from(VigiaApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
