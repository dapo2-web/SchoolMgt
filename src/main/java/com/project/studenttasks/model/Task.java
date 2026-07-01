package com.project.studenttasks.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String description;

    private boolean done = false;

    // Priority: LOW, MEDIUM, HIGH
    private String priority = "MEDIUM";

    // Subject: MATHS, ENGLISH, SCIENCE, HISTORY, OTHER
    private String subject = "OTHER";

    private LocalDate dueDate;

    // One task can have many submissions
    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
    private List<Submission> submissions = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "student_id")
    @JsonIgnore
    private Student student;

    public Task() {}

    public Task(String title, String description, String priority, String subject, LocalDate dueDate, Student student) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.subject = subject;
        this.dueDate = dueDate;
        this.student = student;
    }

    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public List<Submission> getSubmissions() { return submissions; }
    public void setSubmissions(List<Submission> submissions) { this.submissions = submissions; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
}
