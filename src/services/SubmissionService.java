package services;

import contest.ContestManager;
import contest.Problem;
import contest.ProblemManager;
import database.SubmissionRepository;
import models.EvaluationResult;
import models.Submission;
import models.TestCase;
import student.StudentService;

import java.util.ArrayList;

public class SubmissionService {

    private final StudentService studentService;
    private final ContestManager contestManager;
    private final ProblemManager problemManager;
    private final EvaluationService evaluationService;
    private final SubmissionRepository submissionRepository = new SubmissionRepository();

    public SubmissionService(StudentService studentService,
                             ContestManager contestManager,
                             ProblemManager problemManager,
                             EvaluationService evaluationService) {
        if (studentService == null || contestManager == null || problemManager == null
                || evaluationService == null) {
            throw new IllegalArgumentException("Submission service dependencies cannot be null.");
        }
        this.studentService = studentService;
        this.contestManager = contestManager;
        this.problemManager = problemManager;
        this.evaluationService = evaluationService;
    }

    public Submission createSubmission(int studentId, int contestId,
                                       int problemId, String sourceCode) {
        if (studentService.getStudentById(studentId) == null) {
            throw new IllegalArgumentException("Student not found.");
        }
        if (contestManager.getContestById(contestId) == null) {
            throw new IllegalArgumentException("Contest not found.");
        }
        Problem problem = problemManager.getProblemById(problemId);
        if (problem == null) {
            throw new IllegalArgumentException("Problem not found.");
        }
        if (problem.getContestId() != contestId) {
            throw new IllegalArgumentException("Problem does not belong to the specified contest.");
        }
        if (sourceCode == null || sourceCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Source code cannot be empty.");
        }

        Submission draft = new Submission(
                1,
                studentId,
                contestId,
                problemId,
                sourceCode,
                java.time.LocalDateTime.now()
        );
        Submission saved = submissionRepository.save(draft);
        if (saved == null) {
            throw new IllegalStateException("Submission could not be saved. Check the database and referenced records.");
        }
        return saved;
    }

    public boolean attachEvaluationResult(int submissionId, EvaluationResult result) {
        if (submissionId <= 0 || result == null) {
            return false;
        }
        return submissionRepository.saveEvaluationResult(submissionId, result);
    }

    public EvaluationResult evaluateSubmission(int submissionId,
                                               ArrayList<String> actualOutputs) {
        Submission submission = getSubmissionById(submissionId);
        if (submission == null) {
            throw new IllegalArgumentException("Submission not found.");
        }
        Problem problem = problemManager.getProblemById(submission.getProblemId());
        if (problem == null) throw new IllegalArgumentException("Submission problem no longer exists.");
        ArrayList<TestCase> testCases = problemManager.getTestCasesForProblem(problem.getProblemId());
        if (testCases.isEmpty()) {
            throw new IllegalArgumentException("Problem has no test cases.");
        }

        EvaluationResult result = evaluationService.evaluateSubmission(testCases, actualOutputs);
        if (!attachEvaluationResult(submissionId, result)) {
            throw new IllegalStateException("Evaluation result could not be saved.");
        }
        return result;
    }

    public Submission getSubmissionById(int submissionId) {
        return submissionId <= 0 ? null : submissionRepository.findById(submissionId);
    }

    public ArrayList<Submission> getAllSubmissions() {
        return submissionRepository.findAll();
    }

    public ArrayList<Submission> getSubmissionsForProblem(int contestId, int problemId) {
        ArrayList<Submission> matchingSubmissions = new ArrayList<>();
        for (Submission submission : getAllSubmissions()) {
            if (submission.getContestId() == contestId
                    && submission.getProblemId() == problemId) {
                matchingSubmissions.add(submission);
            }
        }
        return matchingSubmissions;
    }
}
