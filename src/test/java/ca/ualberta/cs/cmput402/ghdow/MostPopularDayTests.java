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

// Test class for the `getMostPopularDay()` method in MyGithub class
@RunWith(MockitoJUnitRunner.class)
public class MostPopularDayTests {
    private MyGithub my;
    private HashMap<String, Date> commitToDate;
    private Calendar calendar;

    // The following from Microsoft Copilot, "How can I refactor my test cases to
    // reduce duplication?", 2025-02-27
    // Initialize fixture before each test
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
    }

    // The following from Microsoft Copilot, "How can I refactor my test cases to
    // reduce duplication?", 2025-02-27
    // Helper method to create a mock commit given a name and date
    private void createMockCommit(String mockName, Date date) {
        GHCommit commit = mock(GHCommit.class, mockName);
        my.myCommits.add(commit);
        // Save commit to apply it later to the GHCommitWrapper object
        commitToDate.put(mockName, date);
    }

    // The following from Microsoft Copilot, "How can I refactor my test cases to
    // reduce duplication?", 2025-02-27
    // Helper method to run the `getMostPopularDay` method with mocked GHCommitWrapper objects
    private String runMockedWrapper() throws IOException {
        String mostPopularDay;

        // Mock the GHCommitWrapper constructor to apply the date to the wrapper
        try (MockedConstruction<GHCommitWrapper> ignored = mockConstruction(
                GHCommitWrapper.class,
                (mock, context) -> {
                    // Get the commit this wrapper was constructed with
                    GHCommit commit = (GHCommit) context.arguments().get(0);
                    assertNotNull(commit);

                    // Get the mock name from Mockito
                    String commitName = mockingDetails(commit)
                            .getMockCreationSettings()
                            .getMockName()
                            .toString();

                    // Confirm that GHCommitWrapper was constructed with one of our mock commits
                    assertTrue(commitToDate.containsKey(commitName));
                    // Get the date associated with the mock GHCommit object
                    Date date = commitToDate.get(commitName);
                    // Apply the date to the mock GHCommitWrapper
                    when(mock.getCommitDate()).thenReturn(date);
                }
        )) {
            // Run the getMostPopularDay method with mocked GHCommitWrapper objects
            mostPopularDay = my.getMostPopularDay();
        }

        // Return the string returned by the method
        return mostPopularDay;
    }

    // Test the `getMostPopularDay()` method returns the correct day when all commits are on the same day
    @Test
    void multipleCommitsSameDay() throws IOException {
        // Set the commit date to a Saturday
        calendar.set(2025, Calendar.FEBRUARY, 1);
        Date commitDate = calendar.getTime();

        // Create 7 mock commits on the same day
        for (int i = 0; i < 7; i++) {
            String commitMockName = String.format("commit #%d", i);
            // The following from Microsoft Copilot, "How can I mock the list of commits in my test?", 2025-02-26
            createMockCommit(commitMockName, commitDate);
        }

        // Run the getMostPopularDay() method with mocked GHCommitWrapper objects
        String mostPopularDay = runMockedWrapper();

        // Confirm that the most popular day is Saturday
        assertNotNull(mostPopularDay);
        assertEquals("Saturday", mostPopularDay);
    }

    // Test the `getMostPopularDa()` method properly handles a tie in the number of commits
    @Test
    void tiedNumberOfCommits() throws IOException {
        // Create 1 mock commit on each day of the week
        for (int i = 1; i <= 7; i++) {
            calendar.set(2025, Calendar.FEBRUARY, i);
            createMockCommit("commit #" + i, calendar.getTime());
        }

        // Run the getMostPopularDay method with mocked GHCommitWrapper objects
        String mostPopularDay = runMockedWrapper();

        // Confirm that the tie-breaker is handled correctly
        // The getMostPopularDay method handles tie-breakers by returning the earliest day in the week starting with Sunday
        // i.e. if Sunday and Monday have the same number of commits, Sunday is returned
        assertNotNull(mostPopularDay);
        assertEquals("Sunday", mostPopularDay);
    }

    // Test the `getMostPopularDay` will return the most popular day when there are multiple commits on different days
    @Test
    void multipleCommitsPerDay() throws IOException {
        // Create 2 mock commit on each day of the week, plus an extra commit on Saturday
        for (int i = 1; i <= 15; i++) {
            calendar.set(2025, Calendar.FEBRUARY, i);
            createMockCommit("commit #" + i, calendar.getTime());
        }

        // Run the getMostPopularDay method with mocked GHCommitWrapper objects
        String mostPopularDay = runMockedWrapper();

        // Confirm that the most popular day is Saturday even when there are multiple commits on other days
        assertNotNull(mostPopularDay);
        assertEquals("Saturday", mostPopularDay);
    }

    // Test the error handling mechanism when a commit has an invalid date
    @Test
    void commitsWithInvalidDates() throws IOException {
        // Create 5 mock commits with invalid (null) dates
        for (int i = 0; i < 5; i++) {
            createMockCommit("commit #" + i, null);
        }

        // Run the getMostPopularDay method with mocked GHCommitWrapper objects
        String mostPopularDay = runMockedWrapper();

        // Verify that the method handles commits with invalid dates
        assertNotNull(mostPopularDay);
        assertEquals("Invalid date", mostPopularDay);
    }

    // Test the error handling mechanism when there are no commits
    @Test
    void noCommits() throws IOException {
        // Don't need to call the GHCommitWrapper constructor since there are no commits
        // Call the method and confirm that no commits were found
        String mostPopularDay = my.getMostPopularDay();
        assertNotNull(mostPopularDay);
        assertEquals("No commits", mostPopularDay);
    }

}
