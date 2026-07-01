package com.project.studenttasks;

import com.project.studenttasks.model.Student;
import com.project.studenttasks.model.Submission;
import com.project.studenttasks.model.Task;
import com.project.studenttasks.model.Teacher;
import com.project.studenttasks.repository.StudentRepository;
import com.project.studenttasks.repository.SubmissionRepository;
import com.project.studenttasks.repository.TaskRepository;
import com.project.studenttasks.repository.TeacherRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {

    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final TaskRepository taskRepository;
    private final SubmissionRepository submissionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(TeacherRepository teacherRepository,
                      StudentRepository studentRepository,
                      TaskRepository taskRepository,
                      SubmissionRepository submissionRepository,
                      PasswordEncoder passwordEncoder) {
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.taskRepository = taskRepository;
        this.submissionRepository = submissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        // Create teacher
        Teacher teacher = new Teacher("mrsmith", passwordEncoder.encode("password123"));
        teacherRepository.save(teacher);

        // Create students
        Student alice = new Student("Alice Johnson", "alice", passwordEncoder.encode("student123"), "Grade 10A");
        alice.setTeacher(teacher);
        studentRepository.save(alice);

        Student bob = new Student("Bob Williams", "bob", passwordEncoder.encode("student123"), "Grade 10A");
        bob.setTeacher(teacher);
        studentRepository.save(bob);

        Student carol = new Student("Carol Smith", "carol", passwordEncoder.encode("student123"), "Grade 10B");
        carol.setTeacher(teacher);
        studentRepository.save(carol);

        Student david = new Student("David Brown", "david", passwordEncoder.encode("student123"), "Grade 10B");
        david.setTeacher(teacher);
        studentRepository.save(david);

        // Tasks for Alice
        Task t1 = new Task("Complete Algebra worksheet", "Solve all problems on page 45-46", "HIGH", "MATHS", LocalDate.now().plusDays(2), alice);
        taskRepository.save(t1);

        Task t2 = new Task("Write essay on Romeo and Juliet", "Minimum 500 words, focus on themes", "MEDIUM", "ENGLISH", LocalDate.now().plusDays(5), alice);
        taskRepository.save(t2);

        Task t2b = new Task("Science lab report", "Document the experiment results from class", "HIGH", "SCIENCE", LocalDate.now().minusDays(1), alice);
        taskRepository.save(t2b);

        // Tasks for Bob
        Task t3 = new Task("History timeline project", "Create a timeline of World War 2 events", "MEDIUM", "HISTORY", LocalDate.now().plusDays(7), bob);
        taskRepository.save(t3);

        Task t4 = new Task("Physics equations practice", "Chapter 3 exercises 1-20", "HIGH", "SCIENCE", LocalDate.now().minusDays(2), bob);
        t4.setDone(true);
        taskRepository.save(t4);

        Task t4b = new Task("English reading comprehension", "Read pages 100-120 and answer questions", "LOW", "ENGLISH", LocalDate.now().plusDays(3), bob);
        taskRepository.save(t4b);

        // Tasks for Carol
        Task t5 = new Task("Maths test revision", "Revise chapters 1-5 for upcoming test", "HIGH", "MATHS", LocalDate.now().plusDays(1), carol);
        taskRepository.save(t5);

        Task t6 = new Task("Biology diagram labelling", "Label all parts of the cell diagram", "LOW", "SCIENCE", LocalDate.now().plusDays(4), carol);
        t6.setDone(true);
        taskRepository.save(t6);

        // Tasks for David
        Task t7 = new Task("Geography map work", "Complete the map of Africa with capitals", "MEDIUM", "OTHER", LocalDate.now().plusDays(6), david);
        taskRepository.save(t7);

        Task t8 = new Task("English grammar exercises", "Complete workbook pages 33-37", "LOW", "ENGLISH", LocalDate.now().minusDays(3), david);
        taskRepository.save(t8);

        // Sample submission from Alice on task 1
        Submission sub1 = new Submission();
        sub1.setContent("I have completed all the algebra problems. Question 5 was tricky but I used the quadratic formula to solve it.");
        sub1.setStatus("SUBMITTED");
        sub1.setTask(t1);
        sub1.setStudent(alice);
        sub1.setSubmittedAt(LocalDateTime.now().minusHours(3));
        submissionRepository.save(sub1);

        // Graded submission from Bob
        Submission sub2 = new Submission();
        sub2.setContent("Here is my completed physics equations practice. I managed to solve 18 out of 20.");
        sub2.setStatus("GRADED");
        sub2.setScore(85);
        sub2.setFeedback("Good work Bob! You need to revisit question 14 and 17 on Newton's third law.");
        sub2.setTask(t4);
        sub2.setStudent(bob);
        sub2.setSubmittedAt(LocalDateTime.now().minusDays(1));
        submissionRepository.save(sub2);

        System.out.println("=== Dummy data loaded ===");
        System.out.println("Teacher login  → username: mrsmith   password: password123");
        System.out.println("Student logins → username: alice/bob/carol/david   password: student123");
    }
}
