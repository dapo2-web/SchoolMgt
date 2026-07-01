package com.project.studenttasks.controller;

import com.project.studenttasks.model.Task;
import com.project.studenttasks.repository.StudentRepository;
import com.project.studenttasks.repository.TaskRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students/{studentId}/tasks")
public class TaskController {

    private final TaskRepository taskRepository;
    private final StudentRepository studentRepository;

    public TaskController(TaskRepository taskRepository, StudentRepository studentRepository) {
        this.taskRepository = taskRepository;
        this.studentRepository = studentRepository;
    }

    private String getCurrentUsername() {
        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        return name.contains(":") ? name.split(":")[1] : name;
    }

    private String getCurrentRole() {
        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        return name.startsWith("STUDENT:") ? "STUDENT" : "TEACHER";
    }

    private boolean studentBelongsToTeacher(Long studentId) {
        return studentRepository.findById(studentId)
                .map(s -> s.getTeacher().getUsername().equals(getCurrentUsername()))
                .orElse(false);
    }

    // POST /students/1/tasks — Teacher only
    @PostMapping
    public ResponseEntity<?> addTask(@PathVariable Long studentId, @RequestBody Task task) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        if (!studentBelongsToTeacher(studentId)) return ResponseEntity.status(403).build();

        return studentRepository.findById(studentId)
                .map(student -> {
                    task.setStudent(student);
                    return ResponseEntity.ok(taskRepository.save(task));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /students/1/tasks — Teacher or the student themselves
    @GetMapping
    public ResponseEntity<List<Task>> getTasks(@PathVariable Long studentId) {
        String role = getCurrentRole();
        if ("TEACHER".equals(role) && !studentBelongsToTeacher(studentId)) {
            return ResponseEntity.status(403).build();
        }
        if ("STUDENT".equals(role)) {
            // Make sure student is only viewing their own tasks
            String username = getCurrentUsername();
            boolean isOwn = studentRepository.findById(studentId)
                    .map(s -> s.getUsername().equals(username))
                    .orElse(false);
            if (!isOwn) return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(taskRepository.findByStudentId(studentId));
    }

    // PATCH /students/1/tasks/2/done — Teacher only
    @PatchMapping("/{taskId}/done")
    public ResponseEntity<Task> markTaskDone(@PathVariable Long studentId, @PathVariable Long taskId) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        if (!studentBelongsToTeacher(studentId)) return ResponseEntity.status(403).build();

        return taskRepository.findById(taskId)
                .filter(task -> task.getStudent().getId().equals(studentId))
                .map(task -> {
                    task.setDone(true);
                    return ResponseEntity.ok(taskRepository.save(task));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // PATCH /students/1/tasks/2 — Edit task — Teacher only
    @PatchMapping("/{taskId}")
    public ResponseEntity<Task> editTask(@PathVariable Long studentId,
                                         @PathVariable Long taskId,
                                         @RequestBody Map<String, Object> body) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        if (!studentBelongsToTeacher(studentId)) return ResponseEntity.status(403).build();

        return taskRepository.findById(taskId)
                .filter(task -> task.getStudent().getId().equals(studentId))
                .map(task -> {
                    if (body.containsKey("title")) task.setTitle((String) body.get("title"));
                    if (body.containsKey("description")) task.setDescription((String) body.get("description"));
                    if (body.containsKey("priority")) task.setPriority((String) body.get("priority"));
                    if (body.containsKey("subject")) task.setSubject((String) body.get("subject"));
                    if (body.containsKey("dueDate")) task.setDueDate(java.time.LocalDate.parse((String) body.get("dueDate")));
                    return ResponseEntity.ok(taskRepository.save(task));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /students/1/tasks/2 — Teacher only
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long studentId, @PathVariable Long taskId) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        if (!studentBelongsToTeacher(studentId)) return ResponseEntity.status(403).build();

        return taskRepository.findById(taskId)
                .filter(task -> task.getStudent().getId().equals(studentId))
                .map(task -> {
                    taskRepository.delete(task);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
