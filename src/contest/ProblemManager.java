package contest;

import database.ProblemRepository;
import database.TestCaseRepository;
import models.TestCase;

import java.util.ArrayList;

/** Coordinates problem and test-case workflows over their JDBC repositories. */
public class ProblemManager {

    private final ProblemRepository problemRepository = new ProblemRepository();
    private final TestCaseRepository testCaseRepository = new TestCaseRepository();
    private final ContestManager contestManager;

    public ProblemManager(ContestManager contestManager) {
        if (contestManager == null) throw new IllegalArgumentException("Contest manager cannot be null.");
        this.contestManager = contestManager;
    }

    public Problem addProblem(int contestId, String title, String description,
                              String difficulty, int maxScore, String sampleInput,
                              String sampleOutput) {
        if (contestId <= 0 || contestManager.getContestById(contestId) == null) {
            throw new IllegalArgumentException("Contest not found.");
        }
        Problem draft = new Problem(1, contestId, title, description, difficulty,
                maxScore, sampleInput, sampleOutput);
        Problem saved = problemRepository.save(draft);
        if (saved == null) {
            System.out.println("Problem was not saved. Check the database connection and contest ID.");
            return null;
        }
        System.out.println("Problem added successfully!");
        System.out.println("Generated Problem ID: " + saved.getProblemId());
        return saved;
    }

    public TestCase addTestCase(int problemId, String input,
                                String expectedOutput, double marks) {
        if (getProblemById(problemId) == null) throw new IllegalArgumentException("Problem not found.");
        if (input == null || expectedOutput == null || !Double.isFinite(marks) || marks <= 0) {
            throw new IllegalArgumentException("Test case input, expected output, and positive marks are required.");
        }
        TestCase saved = testCaseRepository.save(problemId, new TestCase(1, input, expectedOutput, marks));
        if (saved == null) System.out.println("Test case was not saved. Check the database connection.");
        return saved;
    }

    public ArrayList<TestCase> getTestCasesForProblem(int problemId) {
        if (problemId <= 0 || getProblemById(problemId) == null) return new ArrayList<>();
        return testCaseRepository.findByProblemId(problemId);
    }

    public void viewAllProblems() {
        ArrayList<Problem> problems = getAllProblems();
        if (problems.isEmpty()) {
            System.out.println("No problems available.");
            return;
        }
        System.out.println("\n========== ALL PROBLEMS ==========");
        for (Problem problem : problems) problem.displayProblem();
    }

    public Problem searchProblemById(int problemId) {
        return problemId <= 0 ? null : problemRepository.findById(problemId);
    }

    public boolean updateProblem(int problemId, String title, String description,
                                 String difficulty, int maxScore, String sampleInput,
                                 String sampleOutput) {
        Problem problem = searchProblemById(problemId);
        if (problem == null) {
            System.out.println("Problem not found!");
            return false;
        }
        problem.setProblemTitle(title);
        problem.setDescription(description);
        problem.setDifficulty(difficulty);
        problem.setMaxScore(maxScore);
        problem.setSampleInput(sampleInput);
        problem.setSampleOutput(sampleOutput);
        boolean updated = problemRepository.update(problem);
        if (updated) System.out.println("Problem updated successfully!");
        return updated;
    }

    public boolean deleteProblem(int problemId) {
        if (searchProblemById(problemId) == null) {
            System.out.println("Problem not found!");
            return false;
        }
        boolean deleted = problemRepository.delete(problemId);
        if (deleted) System.out.println("Problem deleted successfully!");
        return deleted;
    }

    public void viewProblemsByContestId(int contestId) {
        boolean found = false;
        System.out.println("\nProblems for Contest ID: " + contestId);
        for (Problem problem : problemRepository.findByContestId(contestId)) {
            problem.displayProblem();
            found = true;
        }
        if (!found) System.out.println("No problems found for this contest.");
    }

    public Problem getProblemById(int problemId) {
        return searchProblemById(problemId);
    }

    public ArrayList<Problem> getAllProblems() {
        return problemRepository.findAll();
    }
}
