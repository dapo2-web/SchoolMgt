package com.project.studenttasks.repository;

import com.project.studenttasks.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByTeacherId(Long teacherId);
    List<Student> findByTeacherIdAndNameContainingIgnoreCase(Long teacherId, String name);
    Optional<Student> findByUsername(String username);
}