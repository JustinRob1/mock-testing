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

// Test class for the `getMostPopularMonth()` method in MyGithub class
@RunWith(MockitoJUnitRunner.class)
public class MostPopularMonthTests {
    private MyGithub my;
    private HashMap<String, Date> commitToDate;
    private Calendar calendar;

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

    // Helper method to create a mock commit given a name and date
    private void createMockCommit(String mockName, Date date) {
        GHCommit commit = mock(GHCommit.class, mockName);
        my.myCommits.add(commit);
        // Save commit to apply it later to the GHCommitWrapper object
        commitToDate.put(mockName, date);
    }

    // Helper method to run the `getMostPopularMonth()` method with mocked GHCommitWrapper objects
    private String runMockedWrapper() throws IOException {
        String mostPopularMonth;

        // Mock the GHCommitWrapper constructor to apply the commit date to the GHCommitWrapper object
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
            // Run the getMostPopularMonth method with mocked GHCommitWrapper objects
            mostPopularMonth = my.getMostPopularMonth();
        }

        return mostPopularMonth;
    }

    // Test the `getMostPopularMonth()` method returns the correct month when all commits are in the same month
    @Test
    void multipleCommitsSameMonth() throws IOException {
        // Set the commit date to February
        calendar.set(2025, Calendar.FEBRUARY, 1);
        Date commitDate = calendar.getTime();

        // Create 10 mock commits in the same month
        for (int i = 0; i < 10; i++) {
            String commitMockName = String.format("commit #%d", i);
            createMockCommit(commitMockName, commitDate);
        }

        // Run the getMostPopularMonth method with mocked GHCommitWrapper objects
        String mostPopularMonth = runMockedWrapper();

        // Confirm that the most popular month is February
        assertNotNull(mostPopularMonth);
        assertEquals("February", mostPopularMonth);
    }

    // Test the `getMostPopularMonth` method properly handles a tie in the number of commits
    @Test
    void tiedNumberOfCommits() throws IOException {
        // Create 1 mock commit for each month of the year
        for (int i = 0; i < 12; i++) {
            calendar.set(2025, i, 1);
            createMockCommit("commit #" + i, calendar.getTime());
        }

        // Run the getMostPopularMonth method with mocked GHCommitWrapper objects
        String mostPopularMonth = runMockedWrapper();

        // Confirm that the tie-breaker is handled correctly
        // The getMostPopularMonth() method handles tie-breakers by returning the earliest month in the year starting with January
        assertNotNull(mostPopularMonth);
        assertEquals("January", mostPopularMonth);
        System.out.println("Most Popular Month: " + mostPopularMonth);
    }

    // Test the `getMostPopularMonth` will return the most popular month when there are multiple commits in different months
    @Test
    void multipleCommitsPerMonth() throws IOException {
        // Create 2 mock commits in each month of the year, plus an extra commit in January
        for (int i = 0; i < 25; i++) {
            calendar.set(2025, i % 12, 1);
            createMockCommit("getMostPopularMonth commit #" + i, calendar.getTime());
        }

        // Run the getMostPopularMonth method with mocked GHCommitWrapper objects
        String mostPopularMonth = runMockedWrapper();

        // Confirm that the most popular month is January even when there are multiple commits in other months
        assertNotNull(mostPopularMonth);
        assertEquals("January", mostPopularMonth);
        System.out.println("Most Popular Month: " + mostPopularMonth);
    }

    // Test the error handling mechanism of the `getMostPopularMonth` method when there are commits with invalid dates
    @Test
    void commitsWithInvalidDates() throws IOException {
        // Create 5 mock commits with invalid (null) dates
        for (int i = 0; i < 5; i++) {
            createMockCommit("getMostPopularMonth commit #" + i, null);
        }

        // Run the getMostPopularMonth method with mocked GHCommitWrapper objects
        String mostPopularMonth = runMockedWrapper();

        // Verify that the method handles commits with invalid dates
        assertNotNull(mostPopularMonth);
        assertEquals("Error: Commit date is null after 3 attempts", mostPopularMonth);
    }

    // Test the error handling mechanism of the `getMostPopularMonth` method when there are no commits
    @Test
    void noCommits() throws IOException {
        // Don't need to call the GHCommitWrapper constructor since there are no commits
        // Call the method and confirm that no commits were found
        String mostPopularMonth = my.getMostPopularMonth();
        assertNotNull(mostPopularMonth);
        assertEquals("Error: No commits after 3 attempts", mostPopularMonth);
    }
}
