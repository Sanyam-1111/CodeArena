package services;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import models.EvaluationResult;
import models.TestCase;
import java.util.ArrayList;
import java.util.List;

public class EvaluationService {

    private static final int MAX_WORKERS = 4;

    private ScoreCalculator scoreCalculator;
    private RuntimeEvaluator runtimeEvaluator;

    public EvaluationService() {
        scoreCalculator = new ScoreCalculator();
        runtimeEvaluator = new RuntimeEvaluator();
    }

    public EvaluationResult evaluateSubmission(ArrayList<TestCase> testCases, ArrayList<String> actualOutputs,
            double marksPerTestCase) {
        return evaluate(testCases, actualOutputs, marksPerTestCase, false);
    }

    public EvaluationResult evaluateSubmission(
            ArrayList<TestCase> testCases,
            ArrayList<String> actualOutputs) {

        if (testCases == null || actualOutputs == null) {
            throw new IllegalArgumentException(
                    "Test cases and outputs cannot be null.");
        }

        if (testCases.size() != actualOutputs.size()) {
            throw new IllegalArgumentException(
                    "Test cases and outputs must have equal sizes.");
        }

        if (testCases.isEmpty()) {
            return new EvaluationResult(0, 0, 0, 0.0, "Failed", 0);
        }

        for (int i = 0; i < testCases.size(); i++) {
            if (testCases.get(i) == null || actualOutputs.get(i) == null) {
                throw new IllegalArgumentException(
                        "Test cases and outputs cannot contain null values.");
            }
        }

        int workerCount = Math.min(testCases.size(), MAX_WORKERS);
        ExecutorService executor = Executors.newFixedThreadPool(workerCount);

        long startTime = System.nanoTime();

        try {
            ArrayList<Callable<Boolean>> tasks = new ArrayList<>();

            for (int i = 0; i < testCases.size(); i++) {
                final String expected = testCases.get(i).getExpectedOutput().trim();
                final String actual = actualOutputs.get(i).trim();

                tasks.add(() -> expected.equals(actual));
            }

            List<Future<Boolean>> results = executor.invokeAll(tasks);
            long evaluationTime = System.nanoTime() - startTime;

            int passed = 0;
            int failed = 0;
            double score = 0.0;

            for (int i = 0; i < results.size(); i++) {
                if (results.get(i).get()) {
                    passed++;
                    score += testCases.get(i).getMarks();
                } else {
                    failed++;
                }
            }

            String status;
            if (passed == testCases.size()) {
                status = "Accepted";
            } else if (passed == 0) {
                status = "Failed";
            } else {
                status = "Partial";
            }

            return new EvaluationResult(
                    testCases.size(),
                    passed,
                    failed,
                    score,
                    status,
                    evaluationTime);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Evaluation was interrupted.", e);

        } catch (ExecutionException e) {
            throw new IllegalStateException(
                    "A test case comparison failed.", e);

        } finally {
            executor.shutdown();
        }
    }

    private EvaluationResult evaluate(ArrayList<TestCase> testCases,
            ArrayList<String> actualOutputs,
            double marksPerTestCase,
            boolean usePerCaseMarks) {
        if (testCases == null || actualOutputs == null) {
            throw new IllegalArgumentException("Test cases and outputs cannot be null.");
        }
        if (testCases.size() != actualOutputs.size()) {
            throw new IllegalArgumentException("Test cases and outputs must have equal sizes");
        }

        int[] passed = { 0 };
        int[] failed = { 0 };
        double[] score = { 0.0 };
        String[] status = { "" };

        int totalTestCases = testCases.size();

        long evaluationTime = runtimeEvaluator.measureExecutionTime(() -> {

            for (int i = 0; i < testCases.size(); i++) {
                String expected = testCases.get(i).getExpectedOutput();
                String actual = actualOutputs.get(i);

                if ((expected.trim()).equals(actual.trim())) {
                    passed[0]++;
                    if (usePerCaseMarks) {
                        score[0] += testCases.get(i).getMarks();
                    }
                } else {
                    failed[0]++;
                }
            }

            if (!usePerCaseMarks) {
                score[0] = scoreCalculator.calculateScore(passed[0], marksPerTestCase);
            }

            if (totalTestCases == 0) {
                status[0] = "Failed";
            } else if (passed[0] == totalTestCases) {
                status[0] = "Accepted";
            } else if (passed[0] == 0) {
                status[0] = "Failed";
            } else {
                status[0] = "Partial";
            }

        });

        return new EvaluationResult(totalTestCases, passed[0], failed[0], score[0], status[0], evaluationTime);
    }
}
