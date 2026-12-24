package com.saluro;

import com.saluro.config.AdminProperties;
import com.saluro.config.CorsProperties;
import com.saluro.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({JwtProperties.class, CorsProperties.class, AdminProperties.class})
public class SaluroApplication {
    public static void main(String[] args) {
        SpringApplication.run(SaluroApplication.class, args);
    }
}
