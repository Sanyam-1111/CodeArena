package contest;

import database.ContestRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class ContestManager {

    private final ContestRepository repository = new ContestRepository();

    public Contest addContest(String contestName, String description,
                              LocalDateTime startTime, LocalDateTime endTime) {
        if (contestName == null || contestName.trim().isEmpty()) {
            throw new IllegalArgumentException("Contest name cannot be empty.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Contest description cannot be empty.");
        }
        validateContestDates(startTime, endTime);

        Contest contest = repository.save(contestName.trim(), description.trim(), startTime, endTime);
        if (contest != null) {
            System.out.println("Contest added successfully!");
            System.out.println("Generated Contest ID: " + contest.getContestId());
        }
        return contest;
    }

    public void viewAllContests() {
        ArrayList<Contest> contests = repository.findAll();
        if (contests.isEmpty()) {
            System.out.println("No contests available.");
            return;
        }
        System.out.println("\n========== ALL CONTESTS ==========");
        for (Contest contest : contests) {
            contest.displayContest();
        }
    }

    public Contest searchContestById(int contestId) {
        if (contestId <= 0) {
            return null;
        }
        return repository.findById(contestId);
    }

    public boolean updateContest(int contestId, String contestName, String description,
                                 LocalDateTime startTime, LocalDateTime endTime) {
        Contest contest = searchContestById(contestId);
        if (contest == null) {
            System.out.println("Contest not found!");
            return false;
        }
        if (contestName == null || contestName.trim().isEmpty()) {
            throw new IllegalArgumentException("Contest name cannot be empty.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Contest description cannot be empty.");
        }
        validateContestDates(startTime, endTime);

        contest.setContestName(contestName.trim());
        contest.setDescription(description.trim());
        contest.setStartTime(startTime);
        contest.setEndTime(endTime);

        boolean updated = repository.update(contest);
        if (updated) {
            System.out.println("Contest updated successfully!");
        }
        return updated;
    }

    public boolean deleteContest(int contestId) {
        if (searchContestById(contestId) == null) {
            System.out.println("Contest not found!");
            return false;
        }
        boolean deleted = repository.delete(contestId);
        if (deleted) {
            System.out.println("Contest deleted successfully!");
        }
        return deleted;
    }

    public Contest getContestById(int contestId) {
        return searchContestById(contestId);
    }

    public ArrayList<Contest> getAllContests() {
        return repository.findAll();
    }

    private void validateContestDates(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Contest dates cannot be null.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
    }
}