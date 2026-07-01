package com.project.studenttasks.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The student's written response
    @Column(columnDefinition = "TEXT")
    private String content;

    // PENDING, SUBMITTED, LATE, GRADED
    private String status = "SUBMITTED";

    // Teacher feedback
    @Column(columnDefinition = "TEXT")
    private String feedback;

    // Score out of 100
    private Integer score;

    private LocalDateTime submittedAt = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "task_id")
    @JsonIgnore
    private Task task;

    @ManyToOne
    @JoinColumn(name = "student_id")
    @JsonIgnore
    private Student student;

    public Submission() {}

    public Long getId() { return id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public Task getTask() { return task; }
    public void setTask(Task task) { this.task = task; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    // Helper to expose task and student IDs in JSON
    public Long getTaskId() { return task != null ? task.getId() : null; }
    public Long getStudentId() { return student != null ? student.getId() : null; }
    public String getTaskTitle() { return task != null ? task.getTitle() : null; }
    public String getStudentName() { return student != null ? student.getName() : null; }
}
