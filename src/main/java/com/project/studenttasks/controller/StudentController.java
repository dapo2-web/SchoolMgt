package com.project.studenttasks.controller;

import com.project.studenttasks.model.Student;
import com.project.studenttasks.repository.StudentRepository;
import com.project.studenttasks.repository.TeacherRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentController(StudentRepository studentRepository,
                             TeacherRepository teacherRepository,
                             PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private String getCurrentUsername() {
        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        return name.contains(":") ? name.split(":")[1] : name;
    }

    private String getCurrentRole() {
        String name = SecurityContextHolder.getContext().getAuthentication().getName();
        return name.startsWith("STUDENT:") ? "STUDENT" : "TEACHER";
    }

    // GET /students — Teacher gets their students, student gets their own profile
    @GetMapping
    public ResponseEntity<?> getAllStudents() {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        return teacherRepository.findByUsername(getCurrentUsername())
                .map(teacher -> ResponseEntity.ok(studentRepository.findByTeacherId(teacher.getId())))
                .orElse(ResponseEntity.status(401).build());
    }

    // GET /students/search?name=alice — Teacher searches students by name
    @GetMapping("/search")
    public ResponseEntity<?> searchStudents(@RequestParam String name) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        return teacherRepository.findByUsername(getCurrentUsername())
                .map(teacher -> ResponseEntity.ok(
                        studentRepository.findByTeacherIdAndNameContainingIgnoreCase(teacher.getId(), name)
                ))
                .orElse(ResponseEntity.status(401).build());
    }

    // GET /students/me — Student gets their own profile
    @GetMapping("/me")
    public ResponseEntity<?> getMyProfile() {
        if (!"STUDENT".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        return studentRepository.findByUsername(getCurrentUsername())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /students/{id} — Teacher gets one student
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable Long id) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        String username = getCurrentUsername();
        return studentRepository.findById(id)
                .filter(s -> s.getTeacher().getUsername().equals(username))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /students — Teacher creates a student
    @PostMapping
    public ResponseEntity<?> createStudent(@RequestBody Student student) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();

        if (studentRepository.findByUsername(student.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username already taken"));
        }

        return teacherRepository.findByUsername(getCurrentUsername())
                .map(teacher -> {
                    student.setTeacher(teacher);
                    student.setPassword(passwordEncoder.encode(student.getPassword()));
                    return ResponseEntity.ok(studentRepository.save(student));
                })
                .orElse(ResponseEntity.status(401).build());
    }

    // DELETE /students/{id} — Teacher deletes a student
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (!"TEACHER".equals(getCurrentRole())) return ResponseEntity.status(403).build();
        String username = getCurrentUsername();
        return studentRepository.findById(id)
                .filter(s -> s.getTeacher().getUsername().equals(username))
                .map(s -> {
                    studentRepository.delete(s);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
