package plagiarism;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import leaderboard.LeaderboardService;
import models.Submission;
import models.TestCase;
import services.EvaluationService;
import student.StudentService;

public class WorkflowTest {

    public static void main(String[] args) {
        var evaluation = new EvaluationService();
        var testCases = new ArrayList<>(List.of(new TestCase(1, "2 3", "5", 10)));
        var correct = evaluation.evaluateSubmission(testCases, outputs("5"));
        var wrong = evaluation.evaluateSubmission(testCases, outputs("0"));
        var blank = evaluation.evaluateSubmission(testCases, outputs(""));
        expect("Correct output score", 10.0, correct.getScore());
        expect("Wrong output score", 0.0, wrong.getScore());
        expect("Blank output score", 0.0, blank.getScore());
        try {
            evaluation.evaluateSubmission(testCases, new ArrayList<>());
            throw new AssertionError("An omitted output list entry should be rejected");
        } catch (IllegalArgumentException expected) {
            // The web form sends an empty string for a blank output.
        }

        var students = new StudentService();
        expect("First student created", true, students.registerStudent(1, "First", "first@example.com"));
        expect("Second student created", true, students.registerStudent(2, "Second", "second@example.com"));
        var leaderboard = new LeaderboardService();
        leaderboard.refreshContestLeaderboard(1, List.of(), students);
        expect("Empty leaderboard", 0, leaderboard.generateLeaderboard(1).size());

        var start = LocalDateTime.of(2026, 1, 1, 10, 0);
        var source = "class Main { public static void main(String[] args) { "
                + "java.util.Scanner input = new java.util.Scanner(System.in); "
                + "System.out.println(input.nextInt() + input.nextInt()); } }";
        var first = new Submission(1, 1, 1, 1, source, start);
        var second = new Submission(2, 2, 1, 1, source, start.plusSeconds(1));
        var retry = new Submission(3, 1, 1, 1,
                "class Main { public static void main(String[] args) { System.out.println(0); } }",
                start.plusSeconds(2));
        first.setEvaluationResult(correct);
        second.setEvaluationResult(correct);
        retry.setEvaluationResult(wrong);
        var submissions = List.of(second, retry, first);
        leaderboard.refreshContestLeaderboard(1, submissions, students);
        var standings = leaderboard.generateLeaderboard(1);
        expect("Ranked students", 2, standings.size());
        expect("Earlier best submission wins the tie", 1, standings.get(0).getStudent().getStudentId());
        expect("Best score survives retry", 10.0, standings.get(0).getScore());
        expect("Second student's tied score", 10.0, standings.get(1).getScore());

        var plagiarism = new PlagiarismService();
        expect("Single submission comparisons", 0,
                plagiarism.analyzeProblemSubmissions(List.of(first), 1, 1, 90).getTotalComparisons());
        var report = plagiarism.analyzeProblemSubmissions(submissions, 1, 1, 90);
        expect("Three submissions compared in pairs", 3, report.getTotalComparisons());
        expect("Review flags at 90%", 1, report.getSuspiciousMatches());
        expect("Identical pair flagged at 100%", true, report.getMatches().stream()
                .anyMatch(match -> match.isReviewRecommended() && match.getSimilarityPercentage() == 100.0));
        expect("Review flags at 50%", 3,
                plagiarism.analyzeProblemSubmissions(submissions, 1, 1, 50).getSuspiciousMatches());
        System.out.println("PASS: scoring, leaderboard ranking, and plagiarism matching");
    }

    private static ArrayList<String> outputs(String output) {
        return new ArrayList<>(List.of(output));
    }

    private static void expect(String check, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(check + ": expected " + expected + ", got " + actual);
        }
    }
}
