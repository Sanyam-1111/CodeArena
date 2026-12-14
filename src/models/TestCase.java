package models;

public class TestCase {
    
    private int testCaseId;
    private String input;
    private String expectedOutput;
    private double marks;

    public TestCase(int testCaseId, String input, String expectedOutput, double marks) {
        setTestCaseId(testCaseId);
        setInput(input);
        setExpectedOutput(expectedOutput);
        setMarks(marks);
    }

    public int getTestCaseId() {
        return testCaseId;
    }
    public void setTestCaseId(int testCaseId) {
        if (testCaseId <= 0) throw new IllegalArgumentException("Test case ID must be positive.");
        this.testCaseId = testCaseId;
    }

    public String getInput() {
        return input;
    }
    public void setInput(String input) {
        if (input == null) throw new IllegalArgumentException("Test case input cannot be null.");
        this.input = input;
    }

    public String getExpectedOutput() {
        return expectedOutput;
    }
    public void setExpectedOutput(String expectedOutput) {
        if (expectedOutput == null) throw new IllegalArgumentException("Expected output cannot be null.");
        this.expectedOutput = expectedOutput;
    }

    public double getMarks() {
        return marks;
    }
    public void setMarks(double marks) {
        if (!Double.isFinite(marks) || marks <= 0) {
            throw new IllegalArgumentException("Test case marks must be a positive finite number.");
        }
        this.marks = marks;
    }

    
}
