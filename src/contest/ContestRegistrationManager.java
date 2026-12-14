package contest;

import database.RegistrationRepository;
import student.StudentService;

import java.util.ArrayList;

public class ContestRegistrationManager {

    private final RegistrationRepository repository = new RegistrationRepository();
    private final ContestManager contestManager;
    private final StudentService studentService;

    public ContestRegistrationManager(ContestManager contestManager, StudentService studentService) {
        this.contestManager = contestManager;
        this.studentService = studentService;
    }

    public void registerStudent(int contestId, int studentId) {
        if (contestId <= 0 || studentId <= 0) {
            System.out.println("Contest ID and Student ID must be positive.");
            return;
        }
        if (studentService.getStudentById(studentId) == null) {
            System.out.println("Student not found.");
            return;
        }

        Contest contest = contestManager.getContestById(contestId);
        if (contest == null) {
            System.out.println("Contest not found.");
            return;
        }
        if (contest.getStatus().equalsIgnoreCase("Completed")) {
            System.out.println("Registration is not allowed for completed contests.");
            return;
        }
        if (repository.hasActiveRegistration(contestId, studentId)) {
            System.out.println("Student is already registered for this contest.");
            return;
        }

        ContestRegistration registration = repository.save(contestId, studentId);
        if (registration != null) {
            System.out.println("Student registered successfully!");
            System.out.println("Registration ID: " + registration.getRegistrationId());
        }
    }

    public void viewAllRegistrations() {
        ArrayList<ContestRegistration> registrations = repository.findAll();
        if (registrations.isEmpty()) {
            System.out.println("No registrations found.");
            return;
        }
        System.out.println("\n========== ALL REGISTRATIONS ==========");
        for (ContestRegistration registration : registrations) {
            registration.displayRegistration();
        }
    }

    public void viewStudentsByContestId(int contestId) {
        ArrayList<Integer> studentIds = repository.findActiveStudentIdsByContestId(contestId);
        System.out.println("\nStudents registered for Contest ID: " + contestId);
        if (studentIds.isEmpty()) {
            System.out.println("No registered students found for this contest.");
            return;
        }
        for (int studentId : studentIds) {
            System.out.println("Student ID: " + studentId);
        }
    }

    public void cancelRegistration(int contestId, int studentId) {
        if (contestId <= 0 || studentId <= 0) {
            System.out.println("Invalid ID.");
            return;
        }
        if (repository.cancelActiveRegistration(contestId, studentId)) {
            System.out.println("Registration cancelled successfully!");
        } else {
            System.out.println("Active registration not found.");
        }
    }

    public ContestRegistration getRegistrationById(int registrationId) {
        if (registrationId <= 0) {
            return null;
        }
        return repository.findById(registrationId);
    }

    public ArrayList<ContestRegistration> getAllRegistrations() {
        return repository.findAll();
    }
}