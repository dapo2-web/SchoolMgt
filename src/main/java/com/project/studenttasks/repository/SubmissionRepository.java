package com.project.studenttasks.repository;

import com.project.studenttasks.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByTask_Id(Long taskId);
    List<Submission> findByStudent_Id(Long studentId);
}