package com.taskpulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
public class TaskPulseApplication {

    public static void main(String[] args) {
        String dsUrl = System.getenv("SPRING_DATASOURCE_URL");
        if (dsUrl != null && dsUrl.startsWith("jdbc:mysql:")) {
            System.setProperty("spring.datasource.driver-class-name", "com.mysql.cj.jdbc.Driver");
            System.setProperty("spring.jpa.database-platform", "org.hibernate.dialect.MySQLDialect");
        } else {
            new File("data").mkdirs();
            System.setProperty("spring.datasource.driver-class-name", "org.sqlite.JDBC");
            System.setProperty("spring.jpa.database-platform", "org.hibernate.community.dialect.SQLiteDialect");
        }
        SpringApplication.run(TaskPulseApplication.class, args);
    }
}
