package com.PrepareTest.playground;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class PlaygroundApplication {

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(PlaygroundApplication.class, args);
        System.out.println("Works");
    }
}
