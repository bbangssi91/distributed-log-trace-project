package com.example.observability.app2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import com.example.observability.common.TraceCommonConfiguration;

@SpringBootApplication
@Import(TraceCommonConfiguration.class)
public class App2Application {
    public static void main(String[] args) {
        SpringApplication.run(App2Application.class, args);
    }
}

