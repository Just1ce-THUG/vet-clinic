package com.example.vet_clinic;

import com.example.vet_clinic.entity.MedicalHistory;
import com.example.vet_clinic.entity.Owner;
import com.example.vet_clinic.entity.Pet;
import com.example.vet_clinic.entity.Vet;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class HibernateConfiguration {

    @Bean
    public SessionFactory sessionFactory(
            @Value("${DB_URL}") String dbUrl,
            @Value("${DB_USER}") String dbUser,
            @Value("${DB_PASSWORD}") String dbPassword
    ) {
        org.hibernate.cfg.Configuration configuration =
                new org.hibernate.cfg.Configuration();

        configuration
                .addAnnotatedClass(Pet.class)
                .addAnnotatedClass(MedicalHistory.class)
                .addAnnotatedClass(Owner.class)
                .addAnnotatedClass(Vet.class)
                .addPackage("com.example.vet_clinic")
                .setProperty("hibernate.connection.driver_class", "org.postgresql.Driver")
                .setProperty("hibernate.connection.url", dbUrl)
                .setProperty("hibernate.connection.username", dbUser)
                .setProperty("hibernate.connection.password", dbPassword)
                .setProperty("hibernate.show_sql", "true")
                .setProperty("hibernate.default_schema", "public")
                .setProperty("hibernate.hbm2ddl.auto", "update");

        return configuration.buildSessionFactory();
    }


}
