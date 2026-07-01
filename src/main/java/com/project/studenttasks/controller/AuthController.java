package com.project.studenttasks.controller;

import com.project.studenttasks.model.Student;
import com.project.studenttasks.model.Teacher;
import com.project.studenttasks.repository.StudentRepository;
import com.project.studenttasks.repository.TeacherRepository;
import com.project.studenttasks.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(TeacherRepository teacherRepository,
                          StudentRepository studentRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // POST /auth/teacher/signup
    @PostMapping("/teacher/signup")
    public ResponseEntity<?> teacherSignup(@RequestBody Teacher teacher) {
        if (teacherRepository.existsByUsername(teacher.getUsername())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Username already taken"));
        }
        teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
        teacherRepository.save(teacher);
        return ResponseEntity.ok(Map.of("message", "Teacher account created successfully"));
    }

    // POST /auth/teacher/login
    @PostMapping("/teacher/login")
    public ResponseEntity<?> teacherLogin(@RequestBody Teacher loginRequest) {
        return teacherRepository.findByUsername(loginRequest.getUsername())
                .filter(t -> passwordEncoder.matches(loginRequest.getPassword(), t.getPassword()))
                .map(t -> ResponseEntity.ok(Map.of(
                        "token", jwtUtil.generateToken("TEACHER:" + t.getUsername()),
                        "username", t.getUsername(),
                        "role", "TEACHER"
                )))
                .orElse(ResponseEntity.status(401).body(Map.of("error", "Invalid credentials")));
    }

    // POST /auth/student/login
    @PostMapping("/student/login")
    public ResponseEntity<?> studentLogin(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        return studentRepository.findByUsername(username)
                .filter(s -> passwordEncoder.matches(password, s.getPassword()))
                .map(s -> ResponseEntity.ok(Map.of(
                        "token", jwtUtil.generateToken("STUDENT:" + s.getUsername()),
                        "username", s.getUsername(),
                        "name", s.getName(),
                        "studentClass", s.getStudentClass() != null ? s.getStudentClass() : "",
                        "role", "STUDENT",
                        "id", s.getId()
                )))
                .orElse(ResponseEntity.status(401).body(Map.of("error", "Invalid credentials")));
    }
}
