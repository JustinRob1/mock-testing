package ca.ualberta.cs.cmput402.ghdow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.kohsuke.github.*;
import org.mockito.MockedConstruction;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Test class for the `getAverageTimeBetweenCommits() method in MyGithub class
@RunWith(MockitoJUnitRunner.class)
public class AverageTimeBetweenCommitsTests {
    private MyGithub my;
    private HashMap<String, Date> commitToDate;
    private Calendar calendar;

    // Initialize the fixture before each test
    @BeforeEach
    void setUp() throws IOException {
        // Use a fake token
        String token = "I am a fake token";
        my = new MyGithub(token);
        assertNotNull(my);

        // Mock our GitHub object and initialize the list of commits
        my.gitHub = mock(GitHub.class);
        my.myCommits = new ArrayList<>();
        commitToDate = new HashMap<>();
        calendar = Calendar.getInstance();

        // Set up a fake repository
        String fakeRepoName = "fakeRepo";
        GHRepository fakeRepo = mock(GHRepository.class);

        // Put our fake repository in a map of fake repositories
        Map<String, GHRepository> mockRepos = new HashMap<>();
        mockRepos.put(fakeRepoName, fakeRepo);
        my.myRepos = mockRepos;
    }

    // Helper method to run the `getAverageTimeBetweenCommits` method with mocked GHCommitWrapper objects
    private String runMockedWrapper() throws IOException {
        String avgTime;

        // Mock the GHCommitWrapper constructor to apply the commit date to the GHCommitWrapper object
        try (MockedConstruction<GHCommitWrapper> ignored = mockConstruction(
                GHCommitWrapper.class,
                (mock, context) -> {
                    // Get the commit from the arguments
                    GHCommit commit = (GHCommit) context.arguments().get(0);
                    assertNotNull(commit);

                    // Get the mock name from Mockito
                    String commitName = mockingDetails(commit)
                            .getMockCreationSettings()
                            .getMockName()
                            .toString();

                    // Make sure GHCommitWrapper is being called with the correct commit
                    assertTrue(commitToDate.containsKey(commitName));

                    // Get the date of the commit
                    Date date = commitToDate.get(commitName);

                    // Apply the date to the GHCommitWrapper object
                    when(mock.getCommitDate()).thenReturn(date);
                })) {
            // Calculate the average time between commits
            avgTime = my.getAverageTimeBetweenCommits();
        }

        return avgTime;
    }

    // Test the "getAverageTimeBetweenCommits()" method for a repository with multiple commits
    @Test
    void multipleCommits() throws IOException {
        // Store the mocked commits
        ArrayList<GHCommit> mockCommits = new ArrayList<>();

        // Generate 5 mock commits in our repository, each one day apart
        for (int i = 0; i < 5; i++) {
            // Generate a date for this commit
            calendar.set(2025, Calendar.FEBRUARY, i + 1);
            Date commitDate = calendar.getTime();

            // Give this mock GHCommit a unique Mockito "name"
            String commitMockName = String.format("commit #%d", i);
            GHCommit commit = mock(GHCommit.class, commitMockName);

            // Save the commit and its date
            mockCommits.add(commit);
            commitToDate.put(commitMockName, commitDate);
        }

        // Add the commits to our repository
        my.myCommits = mockCommits;

        // Mock the GHCommitWrapper constructor to apply the commit date to the GHCommitWrapper object
        String avgTime = runMockedWrapper();

        // Each commit is one day apart, so the average time between commits should be one day
        assertEquals("1 days, 0 hours, 0 minutes, 0 seconds", avgTime);
    }

    // Test the "getAverageTimeBetweenCommits()" method for a repository with no commits
    @Test
    void noCommits() throws IOException {
        // Since there are no commits, we don't need to mock anything
        String avgTime = my.getAverageTimeBetweenCommits();
        // If there are no commits, the average time should be 0
        assertEquals("0 days, 0 hours, 0 minutes, 0 seconds", avgTime);
    }

    // Test the "getAverageTimeBetweenCommits()" method for a repository with a single commit
    @Test
    void singleCommit() throws IOException {
        // Store the mocked commits
        ArrayList<GHCommit> mockCommits = new ArrayList<>();

        // Generate a single mock commit in our repository
        calendar.set(2025, Calendar.FEBRUARY, 1);
        Date commitDate = calendar.getTime();
        String commitMockName = "commit";
        GHCommit commit = mock(GHCommit.class, commitMockName);

        // Save the commit and its date
        mockCommits.add(commit);
        commitToDate.put(commitMockName, commitDate);
        my.myCommits = mockCommits;

        // Mock the GHCommitWrapper constructor to apply the commit date to the GHCommitWrapper object
        String avgTime = runMockedWrapper();

        // Average time should be 0 by default
        assertEquals("0 days, 0 hours, 0 minutes, 0 seconds", avgTime);
    }

    // Test the "getAverageTimeBetweenCommits()" method for commits with a large time difference
    @Test
    void largeTimeDifference() throws IOException {
        // Store the mocked commits
        ArrayList<GHCommit> mockCommits = new ArrayList<>();

        // Generate 2 mock commits in our repository, each one year apart
        for (int i = 0; i < 2; i++) {
            // Generate a date for this commit
            calendar.set(2025 + i, Calendar.FEBRUARY, 1);
            Date commitDate = calendar.getTime();

            // Give this mock GHCommit a unique Mockito "name"
            String commitMockName = String.format("commit #%d", i);
            GHCommit commit = mock(GHCommit.class, commitMockName);

            // Save the commit and its date
            mockCommits.add(commit);
            commitToDate.put(commitMockName, commitDate);
        }

        // Add the commits to our repository
        my.myCommits = mockCommits;

        // Mock the GHCommitWrapper constructor to apply the commit date to the GHCommitWrapper object
        String avgTime = runMockedWrapper();

        // Each commit is one year apart, so the average time between commits should be one year
        assertEquals("365 days, 0 hours, 0 minutes, 0 seconds", avgTime);
    }

    // Test the "getAverageTimeBetweenCommits()" method for out of order commits
    @Test
    void outOfOrderCommits() throws IOException {
        // Store the mocked commits
        ArrayList<GHCommit> mockCommits = new ArrayList<>();

        // Generate 5 mock commits in our repository, each one day apart
        for (int i = 0; i < 5; i++) {
            // Generate a date for this commit
            calendar.set(2025, Calendar.FEBRUARY, i + 1);
            Date commitDate = calendar.getTime();

            // Give this mock GHCommit a unique Mockito "name"
            String commitMockName = String.format("commit #%d", i);
            GHCommit commit = mock(GHCommit.class, commitMockName);

            // Save the commit and its date
            mockCommits.add(commit);
            commitToDate.put(commitMockName, commitDate);
        }

        // Add the commits to our repository in reverse order
        Collections.reverse(mockCommits);
        my.myCommits = mockCommits;

        // Mock the GHCommitWrapper constructor to apply the commit date to the GHCommitWrapper object
        String avgTime = runMockedWrapper();

        // Each commit is one day apart, so the average time between commits should be one day
        assertEquals("1 days, 0 hours, 0 minutes, 0 seconds", avgTime);
    }

    // Test the "getAverageTimeBetweenCommits()" method for commits with invalid dates
    @Test
    void invalidDates() throws IOException {
        // Store the mocked commits
        ArrayList<GHCommit> mockCommits = new ArrayList<>();

        // Generate a single mock commit in our repository with an invalid date
        Date commitDate = null;
        String commitMockName = "commit";
        GHCommit commit = mock(GHCommit.class, commitMockName);

        // Save the commit and its date
        mockCommits.add(commit);
        commitToDate.put(commitMockName, commitDate);

        // Add the commits to our repository
        my.myCommits = mockCommits;

        // Mock the GHCommitWrapper constructor to apply the commit date to the GHCommitWrapper object
        String avgTime = runMockedWrapper();

        // If the date is invalid, then default to 0
        assertEquals("0 days, 0 hours, 0 minutes, 0 seconds", avgTime);
    }

    // Test the "getAverageTimeBetweenCommits()" method for commits with the exact same date
    @Test
    void sameDates() throws IOException {
        // Store the mocked commits
        ArrayList<GHCommit> mockCommits = new ArrayList<>();

        // Generate 2 mock commits in our repository, each with the same date
        calendar.set(2025, Calendar.FEBRUARY, 1);
        Date commitDate = calendar.getTime();
        for (int i = 0; i < 2; i++) {
            // Give this mock GHCommit a unique Mockito "name"
            String commitMockName = String.format("commit #%d", i);
            GHCommit commit = mock(GHCommit.class, commitMockName);

            // Save the commit and its date
            mockCommits.add(commit);
            commitToDate.put(commitMockName, commitDate);
        }

        // Add the commits to our repository
        my.myCommits = mockCommits;

        // Mock the GHCommitWrapper constructor to apply the commit date to the GHCommitWrapper object
        String avgTime = runMockedWrapper();

        // Since all commits are on the same date, the average time between commits should be 0
        assertEquals("0 days, 0 hours, 0 minutes, 0 seconds", avgTime);
    }
}