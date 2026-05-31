package com.example.observability.app3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import com.example.observability.common.TraceCommonConfiguration;

@SpringBootApplication
@Import(TraceCommonConfiguration.class)
public class App3Application {
    public static void main(String[] args) {
        SpringApplication.run(App3Application.class, args);
    }
}

