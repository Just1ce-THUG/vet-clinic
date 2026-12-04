
package com.example.vet_clinic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class VetClinicWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(VetClinicWebApplication.class, args);
    }
}
