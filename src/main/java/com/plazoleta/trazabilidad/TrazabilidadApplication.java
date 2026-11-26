package com.plazoleta.trazabilidad;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class TrazabilidadApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrazabilidadApplication.class, args);
    }
}
