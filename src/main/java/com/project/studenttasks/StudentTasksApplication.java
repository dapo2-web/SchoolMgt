package com.project.studenttasks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication is the magic annotation that starts everything.
// It tells Spring: "This is a Spring Boot app — scan for components and wire things up."
@SpringBootApplication
public class StudentTasksApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentTasksApplication.class, args);
    }
}
