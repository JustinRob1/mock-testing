package ca.ualberta.cs.cmput402.ghdow;

import java.io.IOException;

import org.kohsuke.github.*;

import java.util.*;

// Source: https://hub4j.github.io/github-api/apidocs/org.kohsuke.github.api/module-summary.html
// Source: https://docs.oracle.com/javase/8/docs/api/java/util/Calendar.html

public class MyGithub {
    protected GitHub gitHub;
    protected GHPerson myself;
    protected Map<String, GHRepository> myRepos;
    protected List<GHCommit> myCommits;

    public MyGithub(String token) throws IOException {
        gitHub = new GitHubBuilder().withOAuthToken(token).build();
    }

    protected GHPerson getMyself() throws IOException {
        if (myself == null) {
            myself = gitHub.getMyself();
        }
        return myself;
    }

    public String getGithubName() throws IOException {
        return gitHub.getMyself().getLogin();
    }

    protected List<GHRepository> getRepos() throws IOException {
        if (myRepos == null) {
            myRepos = getMyself().getRepositories();
        }
        return new ArrayList<>(myRepos.values());
    }

    // Helper function to find the index of the maximum element in an array
    static protected int argMax(int[] days) {
        int max = Integer.MIN_VALUE;
        int arg = -1;
        for (int i = 0; i < days.length; i++) {
            if (days[i] > max) {
                max = days[i];
                arg = i;
            }
        }
        return arg;
    }

    // Helper function to convert a day integer representation to a string, 1 -> Sunday, 2 -> Monday, etc.
    static protected String intToDay(int day) {
        return switch (day) {
            case Calendar.SUNDAY -> "Sunday";
            case Calendar.MONDAY -> "Monday";
            case Calendar.TUESDAY -> "Tuesday";
            case Calendar.WEDNESDAY -> "Wednesday";
            case Calendar.THURSDAY -> "Thursday";
            case Calendar.FRIDAY -> "Friday";
            case Calendar.SATURDAY -> "Saturday";
            default -> throw new IllegalArgumentException("Not a day: " + day);
        };
    }

    // Helper function to convert a month integer representation to a string, 0 -> January, 1 -> February, etc.
    static private String intToMonth(int month) {
        return switch (month) {
            case Calendar.JANUARY -> "January";
            case Calendar.FEBRUARY -> "February";
            case Calendar.MARCH -> "March";
            case Calendar.APRIL -> "April";
            case Calendar.MAY -> "May";
            case Calendar.JUNE -> "June";
            case Calendar.JULY -> "July";
            case Calendar.AUGUST -> "August";
            case Calendar.SEPTEMBER -> "September";
            case Calendar.OCTOBER -> "October";
            case Calendar.NOVEMBER -> "November";
            case Calendar.DECEMBER -> "December";
            default -> throw new IllegalArgumentException("Not a month: " + month);
        };
    }

    // Returns the day of the week with the most commits
    public String getMostPopularDay() throws IOException {
        final int SIZE = 8;
        int[] days = new int[SIZE];
        Calendar cal = Calendar.getInstance();

        // For each commit, determine the day of the week and increment the corresponding counter
        for (GHCommit commit : getCommits()) {
            Date date = new GHCommitWrapper(commit).getCommitDate();
            // Error handling when the GHCommit object has no date
            if (date == null) {
                return "Invalid date";
            }
            cal.setTime(date);
            int day = cal.get(Calendar.DAY_OF_WEEK);
            days[day] += 1;
        }

        // Error handling for no commits
        if (myCommits == null || myCommits.isEmpty()) {
            return "No commits";
        }

        // Convert the day integer to a string
        return intToDay(argMax(days));
    }

    // Returns the month with the most commits across all repositories
    public String getMostPopularMonth() throws IOException {
        final int SIZE = 12;
        int[] months = new int[SIZE];
        Calendar cal = Calendar.getInstance();
        int attempts = 0;

        // From Microsoft Copilot, "How can I retry a block of code if it fails?", 2025-02-27
        // Allow up to three attempts if an error occurs before returning an error message
        while (attempts < 3) {
            try {
                // For each commit, determine the month and increment the corresponding counter
                for (GHCommit commit : getCommits()) {
                    Date date = new GHCommitWrapper(commit).getCommitDate();
                    // Catch the error and retry the block of code
                    if (date == null) {
                        throw new IOException("Commit date is null");
                    }
                    cal.setTime(date);
                    int month = cal.get(Calendar.MONTH);
                    months[month] += 1;
                }

                // Catch the error and retry the block of code
                if (myCommits == null || myCommits.isEmpty()) {
                    throw new IOException("No commits");
                }

                // Convert the month integer to a string
                return intToMonth(argMax(months));
            } catch (IOException e) {
                //
                attempts++;
                if (attempts == 3) {
                    return "Error: " + e.getMessage() + " after 3 attempts";
                }
            }
        }
        // Return an error message if an unexpected error occurs
        return "Unexpected error";
    }

    // The following function is from Microsoft Copilot, "How do I get the average time between commits?", 2025-02-24
    // Returns the average time between commits across all repositories
    public String getAverageTimeBetweenCommits() throws IOException {
        List<Date> commitDates = new ArrayList<>();

        // Add the commit dates to a list using the GHCommitWrapper class
        for (GHCommit commit : getCommits()) {
            Date date = new GHCommitWrapper(commit).getCommitDate();
            commitDates.add(date);
        }

        if (commitDates.isEmpty()) {
            return "0 days, 0 hours, 0 minutes, 0 seconds";
        }

        // Make sure there are at least two commits to compare, otherwise just return zero
        if (commitDates.size() < 2) {
            return "0 days, 0 hours, 0 minutes, 0 seconds";
        }

        // Sort the commits in chronological order
        commitDates.sort(Date::compareTo);

        // Tracks the total time difference betweent he ith and (i-1)th commit
        long totalDiff = 0;
        // Calculate the difference between each commit date and the previous commit date
        for (int i = 1; i < commitDates.size(); i++) {
            // Date is converted to millisecond offset from the Epoch, then difference is calculated
            // Source: https://docs.oracle.com/javase/8/docs/api/java/util/Calendar.html#getTime--
            long diff = commitDates.get(i).getTime() - commitDates.get(i - 1).getTime();
            totalDiff += diff;
        }

        // Compute the average time difference in milliseconds, then convert to days, hours, minutes, and seconds
        long avgDiff = totalDiff / (commitDates.size() - 1);
        return getTime(avgDiff);
    }

    // The following function is from Microsoft Copilot, "How can I get the average number of open issues?", 2025-02-24
    // Returns the average number of open issues across all repositories
    public Double getAverageOpenIssues() throws IOException {
        int repoCount = 0;

        // For each repository, increment the total open issues and count the number of repositories
        ArrayList<GHIssue> result = new ArrayList<>();
        for (GHRepository repo : getRepos()) {
            // List to store all open issues in the repository
            List<GHIssue> issues = repo.getIssues(GHIssueState.OPEN);
            for (GHIssue issue : issues)
                // Use the GHIssueWrapper class to create a GHIssue object
                result.add((new GHIssueWrapper(issue)).getGHIssue());
            repoCount++;
        }

        // Avoid division by zero if no repositories are found
        if (repoCount == 0) {
            return null;
        }

        // Total number of open issues across all repositories (size of the list)
        int totalOpenIssues = result.size();

        // Calculate the average number of open issues per repository, rounded to two decimal places
        return Math.round((double) totalOpenIssues / repoCount * 100.0) / 100.0;
    }

    // The following function is from Microsoft Copilot, "How do I get PR created date?", 2025-02-27
    // Helper function to get the date when creation date of all closed pull requests across all repositories
    public List<Date> getPrCreatedDate() throws IOException {
        List<Date> result = new ArrayList<>();

        // For each repository, add all closed pull requests to the list
        for (GHRepository repo : getRepos()) {
            try {
                // Get all closed pull requests in the repository
                List<GHPullRequest> pullRequests = repo.getPullRequests(GHIssueState.CLOSED);
                // For each pull request in the repository, add the creation date to the list
                for (GHPullRequest pr : pullRequests) {
                    result.add((new GHPullRequestWrapper(pr)).getCreatedAt());
                }
            } catch (GHFileNotFoundException e) {
                System.out.println("Skipping repo " + repo.getName() + ": No permission to access pull requests.");
            } catch (GHException e) {
                System.out.println("Skipping repo " + repo.getName() + ": " + e.getMessage());
            }
        }

        // Returns list of creation dates of all closed pull requests
        return result;
    }

    // The following function is from Microsoft Copilot, "How do I get PR created date?", 2025-02-27
    // Helper function to get the closed date of all closed pull requests across all repositories
    public List<Date> getPrCloseDate() throws IOException {
        List<Date> result = new ArrayList<>();

        // For each repository, add all closed pull requests to the list
        for (GHRepository repo : getRepos()) {
            try {
                // Get all closed pull requests in the repository
                List<GHPullRequest> pullRequests = repo.getPullRequests(GHIssueState.CLOSED);
                // For each pull request in the repository, add the closed date to the list
                for (GHPullRequest pr : pullRequests) {
                    result.add((new GHPullRequestWrapper(pr)).getClosedAt());
                }
            } catch (GHFileNotFoundException e) {
                System.out.println("Skipping repo " + repo.getName() + ": No permission to access pull requests.");
            } catch (GHException e) {
                System.out.println("Skipping repo " + repo.getName() + ": " + e.getMessage());
            }
        }

        // Returns list of closed dates of all closed pull requests
        return result;
    }

    // Helper function to convert milliseconds to days, hours, minutes, and seconds
    // The following function is from Microsoft Copilot, "How do I convert milliseconds into days, hours, minutes?", 2025-02-24
    private String getTime(long avgDiff) {
        long seconds = avgDiff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        return String.format("%d days, %d hours, %d minutes, %d seconds", days, hours % 24, minutes % 60, seconds % 60);
    }

    // The following function is from Microsoft Copilot, "How do I get the average pull request open time?", 2025-02-27
    // Returns the average time a pull request is open across all repositories
    // Note: We do not consider pull requests that are still open
    public String getAveragePrOpenTime() throws IOException {
        // Get the lists of pull request creation and close dates
        List<Date> openDates = getPrCreatedDate();
        List<Date> closeDates = getPrCloseDate();

        long totalDiff = 0;
        int prCount = 0;

        // For each closed pull request, calculate the time between when the PR was opened/created and when it was closed
        for (int i = 0; i < openDates.size(); i++) {
            Date openDate = openDates.get(i);
            Date closeDate = closeDates.get(i);

            // Error handling when the GHPullRequest object has no open or close date
            if (openDate == null || closeDate == null) {
                return "Error: Invalid date";
            }

            // Error handling when the closed date is before the opened date
            if (closeDate.before(openDate)) {
                return "Error: Closed date is before opened date";
            }

            long diff = closeDate.getTime() - openDate.getTime();
            totalDiff += diff;
            prCount++;
        }

        // Avoid error handling when there are no closed pull requests
        if (prCount == 0) {
            return "Error: No closed pull requests";
        }

        // Compute the average time difference in milliseconds, then convert to days, hours, minutes, and seconds
        long avgDiff = totalDiff / prCount;
        return getTime(avgDiff);
    }

    // The following function is from Microsoft Copilot, "How do I get the average number of collaborators per repository?", 2025-02-24
    // Returns the average number of collaborators per repository
    public Double getAverageCollaborators() throws IOException {
        int repoCount = 0;

        // For each repository, add the number of collaborators to the total
        ArrayList<GHUser> result = new ArrayList<>();
        for (GHRepository repo : getRepos()) {
            // Check if the user has permission to access the repo or if the repo exists at all
            try {
                // Get the list of collaborators for the repository
                GHPersonSet<GHUser> collaborators = repo.getCollaborators();
                // Add each collaborator to the list
                for (GHUser collaborator : collaborators) {
                    result.add((new GHUserWrapper(collaborator)).getGHUser());
                }
                repoCount++;
                // If we cannot access the repo, we skip it
            } catch (GHFileNotFoundException e) {
                // This catches 404 errors (repo not found or permission denied)
                System.out.println("Skipping repo " + repo.getName() + ": No permission to access collaborators.");
            } catch (GHException e) {
                System.out.println("Skipping repo " + repo.getName() + ": " + e.getMessage());
            }
        }

        int totalCollaborators = result.size();

        // Calculate the average number of collaborators per repository, rounded to two decimal places
        return Math.round((double) totalCollaborators / repoCount * 100.0) / 100.0;
    }

    protected Iterable<? extends GHCommit> getCommits() throws IOException {
        if (myCommits == null) {
            myCommits = new ArrayList<>();
            int count = 0;
            for (GHRepository repo: getRepos()) {
                System.out.println("Loading commits: repo " + repo.getName());
                try {
                    for (GHCommit commit : repo.queryCommits().author(getGithubName()).list()) {
                        myCommits.add(commit);
                        count++;
                        if (count % 100 == 0) {
                            System.out.println("Loading commits: " + count);
                        }
                    }
                } catch (GHException e) {
                    if (!e.getCause().getMessage().contains("Repository is empty")) {
                        throw e;
                    }
                }
            }
        }
        return myCommits;
    }

    public ArrayList<Date> getIssueCreateDates() throws IOException {
        ArrayList<Date> result = new ArrayList<>();
        for (GHRepository repo: getRepos()) {
            List<GHIssue> issues = repo.getIssues(GHIssueState.CLOSED);
            for (GHIssue issue: issues)
                result.add((new GHIssueWrapper(issue)).getCreatedAt());
        }
        return result;
    }
}
