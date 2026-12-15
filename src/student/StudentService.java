package student;

import database.StudentRepository;
import models.Student;

import java.util.ArrayList;

public class StudentService {

    private final StudentRepository repository = new StudentRepository();

    public boolean registerStudent(int studentId, String name, String email) {
        if (studentId <= 0) {
            System.out.println("Invalid student ID. Must be a positive number.");
            return false;
        }
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Student name cannot be empty.");
            return false;
        }
        if (!isValidEmail(email)) {
            System.out.println("Invalid email address.");
            return false;
        }
        if (repository.findById(studentId) != null) {
            System.out.println("Student ID " + studentId + " is already registered.");
            return false;
        }
        if (repository.findByEmail(email.trim()) != null) {
            System.out.println("Email " + email.trim() + " is already registered.");
            return false;
        }

        boolean saved = repository.save(new Student(studentId, name.trim(), email.trim()));
        if (saved) {
            System.out.println("Registered student: " + name.trim());
        }
        return saved;
    }

    public Student getStudentById(int studentId) {
        if (studentId <= 0) {
            return null;
        }
        return repository.findById(studentId);
    }

    public Student findStudentByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return repository.findByEmail(email.trim());
    }

    public ArrayList<Student> searchStudentsByName(String keyword) {
        ArrayList<Student> matches = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return matches;
        }
        String query = keyword.trim().toLowerCase();
        for (Student s : repository.findAll()) {
            if (s.getName().toLowerCase().contains(query)) {
                matches.add(s);
            }
        }
        return matches;
    }

    public ArrayList<Student> getAllStudents() {
        return repository.findAll();
    }

    public int getTotalStudents() {
        return repository.findAll().size();
    }

    public boolean updateStudent(int studentId, String newName, String newEmail) {
        if (studentId <= 0) {
            System.out.println("Invalid student ID.");
            return false;
        }
        Student s = repository.findById(studentId);
        if (s == null) {
            System.out.println("Student with ID " + studentId + " not found.");
            return false;
        }
        if (newName == null || newName.trim().isEmpty()) {
            System.out.println("Student name cannot be empty.");
            return false;
        }
        if (!isValidEmail(newEmail)) {
            System.out.println("Invalid email address.");
            return false;
        }
        Student existingEmailOwner = repository.findByEmail(newEmail.trim());
        if (existingEmailOwner != null && existingEmailOwner.getStudentId() != studentId) {
            System.out.println("Email " + newEmail.trim() + " is already used by another student.");
            return false;
        }

        s.setName(newName.trim());
        s.setEmail(newEmail.trim());
        boolean updated = repository.update(s);
        if (updated) {
            System.out.println("Updated student ID " + studentId);
        }
        return updated;
    }

    public boolean deleteStudent(int studentId) {
        if (studentId <= 0 || repository.findById(studentId) == null) {
            System.out.println("Student with ID " + studentId + " not found.");
            return false;
        }
        boolean deleted = repository.delete(studentId);
        if (deleted) {
            System.out.println("Deleted student ID " + studentId);
        }
        return deleted;
    }

    private boolean isValidEmail(String email) {
        return email != null && email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }
}