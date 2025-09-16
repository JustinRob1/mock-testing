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

// Test class for the `getAverageOpenIssues()` method in MyGithub
@RunWith(MockitoJUnitRunner.class)
public class AverageOpenIssuesTests {
    private MyGithub my;

    // Initialize fixture before each test
    @BeforeEach
    void setUp() throws IOException {
        // Use a fake token
        String token = "I am a fake token";
        my = new MyGithub(token);
        assertNotNull(my);

        // Mock GitHub object
        my.gitHub = mock(GitHub.class);
        my.myRepos = new HashMap<>();
    }

    // Helper method to create a mock repository with a given name and mock issues
    private void createMockRepo(String repoName, int numIssues) throws IOException {
        // Mock the repository
        GHRepository repo = mock(GHRepository.class, repoName);
        my.myRepos.put(repoName, repo);

        List<GHIssue> mockIssues = new ArrayList<>();
        // Create a mock GHIssue object for each issue and add it to the list of issues
        for (int i = 0; i < numIssues; i++) {
            GHIssue issue = mock(GHIssue.class, "issue #" + i);
            mockIssues.add(issue);
        }

        // Supply the mock repo with our mock issues
        when(repo.getIssues(GHIssueState.OPEN)).thenReturn(mockIssues);
    }

    // Helper method to run the `getAverageOpenIssues()` method with mocked GHIssueWrapper objects
    private Double runMockedWrapper() throws IOException {
        Double avgOpenIssues;

        // Mock the GHIssueWrapper constructor to apply the issue date to the GHIssueWrapper object
        try (MockedConstruction<GHIssueWrapper> ignored = mockConstruction(
                GHIssueWrapper.class,
                (mock, context) -> {
                    // Get the commit this wrapper was constructed with
                    GHIssue issue = (GHIssue) context.arguments().get(0);
                    assertNotNull(issue);

                    // Get the mock name from Mockito
                    String issueName = mockingDetails(issue)
                            .getMockCreationSettings()
                            .getMockName()
                            .toString();

                    // Make sure GHIssueWrapper was constructed with one of our mock GHIssue objects
                    assertTrue(issueName.contains("issue"));
                }
        )) {
            // Run the `getAverageOpenIssues()` method with mocked GHIssueWrapper objects
            avgOpenIssues = my.getAverageOpenIssues();
        }

        return avgOpenIssues;
    }

    // Test the `getAverageOpenIssues()` method with a single repository with multiple issues
    @Test
    void singleRepoMultipleIssues() throws IOException {
        // Create a mock repository with 10 issues
        createMockRepo("fakeRepo", 10);
        // Run the `getAverageOpenIssues()` method with mocked GHIssueWrapper objects
        Double actualAvg = runMockedWrapper();
        // Single repository with 10 issues, so the average is 10
        assertEquals(10, actualAvg);
    }

    // Test the `getAverageOpenIssues()` method with a single repository with no issues
    @Test
    void noRepos() throws IOException {
        // Since there are no repositories, we don't need to mock anything
        // Call the method and check the error was returned as null
        Double actualAvg = my.getAverageOpenIssues();
        assertNull(actualAvg);
    }

    // Test the `getAverageOpenIssues()` method with a single repository with no issues
    @Test
    void singleRepoNoIssues() throws IOException {
        // Create a mock repository with 0 issues
        createMockRepo("fakeRepo", 0);
        // Run the `getAverageOpenIssues()` method with mocked GHIssueWrapper objects
        Double actualAvg = runMockedWrapper();
        // Single repository with 0 issues, so the average is 0
        assertEquals(0, actualAvg);
    }

    // Test the `getAverageOpenIssues()` method with a multiple repositories with multiple issues
    @Test
    void multipleReposMultipleIssues() throws IOException {
        // Create two mock repositories with 10 and 20 issues
        createMockRepo("fakeRepo1", 10);
        createMockRepo("fakeRepo2", 20);
        // Run the `getAverageOpenIssues()` method with mocked GHIssueWrapper objects
        Double actualAvg = runMockedWrapper();
        // Average of 15 issues
        assertEquals(15, actualAvg);
    }

    // Test the `getAverageOpenIssues()` method with a large number of repositories with multiple issues
    @Test
    void largeNumberOfReposMultipleIssues() throws IOException {
        // Track the total number of issues
        int numRepos = 100;
        int totalIssues = 0;

        // Create 100 mock repositories with 0-9 issues each
        for (int i = 0; i < numRepos; i++) {
            int repoIssues = i % 10;
            totalIssues += repoIssues;
            createMockRepo("repo" + i, repoIssues);
        }

        // Run the `getAverageOpenIssues()` method with mocked GHIssueWrapper objects
        Double actualAvg = runMockedWrapper();
        // The average number of issues should be the total number of issues divided by the number of repositories
        assertEquals((double) totalIssues / numRepos, actualAvg);
    }
}
