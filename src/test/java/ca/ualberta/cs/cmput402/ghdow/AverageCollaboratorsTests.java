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

// Test class for the `getAverageCollaborators()` method in MyGithub class
@RunWith(MockitoJUnitRunner.class)
public class AverageCollaboratorsTests {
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

    // Helper method to create a mock repository with a given name and mock collaborators
    private void createMockCollaborators(String repoName, int numCollaborators) throws IOException {
        // Mock the repository
        GHRepository repo = mock(GHRepository.class, repoName);
        my.myRepos.put(repoName, repo);

        // Create a set of collaborators for the repository
        GHPersonSet<GHUser> collaborators = new GHPersonSet<>();
        // For each collaborator, create a mock GHUser object and add it to the repository
        for (int i = 0; i < numCollaborators; i++) {
            String collaboratorMockName = String.format("collaborator #%d", i);
            GHUser collaborator = mock(GHUser.class, collaboratorMockName);
            collaborators.add(collaborator);
        }

        // Supply the mock repo with our mock collaborators
        when(repo.getCollaborators()).thenReturn(collaborators);
    }

    // Helper method to run the `getAverageCollaborators` method with mocked GHUserWrapper objects
    private Double runMockedWrapper() throws IOException {
        Double avgCollaborators;

        // Mock the GHUserWrapper constructor to apply the collaborator names to the GHUserWrapper object
        try (MockedConstruction<GHUserWrapper> ignored = mockConstruction(
                GHUserWrapper.class,
                (mock, context) -> {
                    // Determine which collaborator was passed to the GHUserWrapper constructor
                    GHUser collaborator = (GHUser) context.arguments().get(0);
                    assertNotNull(collaborator);

                    // Get the mock name from Mockito
                    String collaboratorName = mockingDetails(collaborator)
                            .getMockCreationSettings()
                            .getMockName()
                            .toString();

                    // Make sure that GHUserWrapper was constructed with one of our mock GHUser objects
                    assertTrue(collaboratorName.contains("collaborator"));
                }
        )) {
            // Run the `getAverageCollaborators()` method with mocked GHUserWrapper objects
            avgCollaborators = my.getAverageCollaborators();
        }

        // Return the average number of collaborators
        return avgCollaborators;
    }

    // Test the `getAverageCollaborators()` method with a single repository and multiple collaborators
    @Test
    void singleRepoMultipleCollaborators() throws IOException {
        // Create a single fake repository with 5 collaborators
        createMockCollaborators("fakeRepo", 5);
        // Run the `getAverageCollaborators()` method with mocked GHUserWrapper objects
        Double avgCollaborators = runMockedWrapper();
        // The average number of collaborators should be 5
        assertEquals(5, avgCollaborators);
    }

    // Test the `getAverageCollaborators()` when no repositories exist
    @Test
    void noRepositories() throws IOException {
        // Don't need to mock anything since no repos or collaborators exist
        Double avgCollaborators = my.getAverageCollaborators();
        // Since there are no repositories, the average should be 0
        assertEquals(0, avgCollaborators);
    }

    // Test the `getAverageCollaborators()` method with a single repository and no collaborators
    @Test
    void singleRepoNoCollaborators() throws IOException {
        // Create a single fake repository with 0 collaborators
        createMockCollaborators("fakeRepo", 0);
        // Run the `getAverageCollaborators()` method with mocked GHUserWrapper objects
        Double avgCollaborators = runMockedWrapper();
        // The average number of collaborators should be 0
        assertEquals(0, avgCollaborators);
    }

    // Test the `getAverageCollaborators()` method with multiple repositories and multiple collaborators
    @Test
    void multipleReposMultipleCollaborators() throws IOException {
        // Mock two repositories with 5 and 3 collaborators, respectively
        createMockCollaborators("fakeRepo1", 5);
        createMockCollaborators("fakeRepo2", 3);
        // Run the `getAverageCollaborators()` method with mocked GHUserWrapper objects
        Double avgCollaborators = runMockedWrapper();
        // The average number of collaborators should be 4
        assertEquals(4, avgCollaborators);
    }

    // Test the `getAverageCollaborators()` method with multiple repositories, some with no collaborators, and some with multiple collaborators
    @Test
    void multipleReposMixedCollaborators() throws IOException {
        // Mock three repositories with 4, 0, and 6 collaborators, respectively
        createMockCollaborators("fakeRepo1", 4);
        createMockCollaborators("fakeRepo2", 0);
        createMockCollaborators("fakeRepo3", 6);
        // Run the `getAverageCollaborators()` method with mocked GHUserWrapper objects
        Double avgCollaborators = runMockedWrapper();
        // The average number of collaborators should be 3.33
        assertEquals(3.33, avgCollaborators);
    }

    // Test the `getAverageCollaborators()` method with a large number of repositories and collaborators
    @Test
    void largeNumberOfReposAndCollaborators() throws IOException {
        // The total number of collaborators across all repositories
        int numRepos = 100;
        int totalCollaborators = 0;

        // Mock 100 repositories, each with a random number of collaborators between 0 and 9
        for (int i = 0; i < numRepos; i++) {
            int repoCollaborators = i % 10;
            totalCollaborators += repoCollaborators;
            createMockCollaborators("repo" + i, repoCollaborators);
        }

        // Run the `getAverageCollaborators()` method with mocked GHUserWrapper objects
        Double avgCollaborators = runMockedWrapper();

        // The expected average is totalCollaborators / numRepos
        assertEquals((double) totalCollaborators / numRepos, avgCollaborators);
    }

}