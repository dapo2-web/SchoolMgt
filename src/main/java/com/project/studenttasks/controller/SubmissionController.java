package com.project.studenttasks.controller;

import com.project.studenttasks.model.Submission;
import com.project.studenttasks.repository.StudentRepository;
import com.project.studenttasks.repository.SubmissionRepository;
import com.project.studenttasks.repository.TaskRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
public class SubmissionController {

    private final SubmissionRepository submissionRepository;
    private final TaskRepository taskRepository;
    private final StudentRepository studentRepository;

    public SubmissionController(SubmissionRepository submissionRepository,
                                TaskRepository taskRepository,
                                StudentRepository studentRepository) {
        this.submissionRepository = submissionRepository;
        this.taskRepository = taskRepository;
        this.studentRepository = studentRepository;
    }

    private String getCurrentUsername() {
        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        // Strip role prefix e.g. "STUDENT:alice" -> "alice"
        return name.contains(":") ? name.split(":")[1] : name;
    }

    private String getCurrentRole() {
        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        return name.startsWith("STUDENT:") ? "STUDENT" : "TEACHER";
    }

    // STUDENT: Submit work on a task
    // POST /tasks/{taskId}/submit
    @PostMapping("/tasks/{taskId}/submit")
    public ResponseEntity<?> submitWork(@PathVariable Long taskId, @RequestBody Map<String, String> body) {
        if (!"STUDENT".equals(getCurrentRole())) return ResponseEntity.status(403).build();

        String username = getCurrentUsername();
        return studentRepository.findByUsername(username)
                .map(student -> taskRepository.findById(taskId)
                        .map(task -> {
                            // Check if already submitted
                            List<Submission> existing = submissionRepository.findByTask_Id(taskId);
                            boolean alreadySubmitted = existing.stream()
                                    .anyMatch(s -> s.getStudent().getId().equals(student.getId()));

                            Submission submission;
                            if (alreadySubmitted) {
                                // Resubmit — update existing
                                submission = existing.stream()
                                        .filter(s -> s.getStudent().getId().equals(student.getId()))
                                        .findFirst().get();
                            } else {
                                submission = new Submission();
                                submission.setTask(task);
                                submission.setStudent(student);
                            }

                            submission.setContent(body.get("content"));
                            submission.setSubmittedAt(LocalDateTime.now());

                            // Mark late if past due date
                            boolean isLate = task.getDueDate() != null &&
                                    task.getDueDate().isBefore(java.time.LocalDate.now());
                            submission.setStatus(isLate ? "LATE" : "SUBMITTED");

                            submissionRepository.save(submission);
                            return ResponseEntity.ok(submission);
                        })
                        .orElse(ResponseEntity.notFound().build())
                )
                .orElse(ResponseEntity.status(401).build());
    }

    // STUDENT: View my submissions
    // GET /student/submissions
    @GetMapping("/student/submissions")
    public ResponseEntity<?> getMySubmissions() {
        if (!"STUDENT".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        return studentRepository.findByUsername(getCurrentUsername())
                .map(student -> ResponseEntity.ok(submissionRepository.findByStudent_Id(student.getId())))
                .orElse(ResponseEntity.status(401).build());
    }

    // TEACHER: View all submissions for a task
    // GET /tasks/{taskId}/submissions
    @GetMapping("/tasks/{taskId}/submissions")
    public ResponseEntity<?> getSubmissionsForTask(@PathVariable Long taskId) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        return ResponseEntity.ok(submissionRepository.findByTask_Id(taskId));
    }

    // TEACHER: Grade a submission
    // PATCH /submissions/{submissionId}/grade
    @PatchMapping("/submissions/{submissionId}/grade")
    public ResponseEntity<?> gradeSubmission(@PathVariable Long submissionId,
                                             @RequestBody Map<String, Object> body) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();

        return submissionRepository.findById(submissionId)
                .map(submission -> {
                    if (body.containsKey("score")) {
                        submission.setScore(((Number) body.get("score")).intValue());
                    }
                    if (body.containsKey("feedback")) {
                        submission.setFeedback((String) body.get("feedback"));
                    }
                    submission.setStatus("GRADED");
                    return ResponseEntity.ok(submissionRepository.save(submission));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
