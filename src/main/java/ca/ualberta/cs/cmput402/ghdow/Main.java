package ca.ualberta.cs.cmput402.ghdow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    static String getOAuthToken() throws IOException {
        Path tokenFile = Paths.get(
                System.getProperty("user.home"),
                "githubOAuthToken.txt"
        );
        String token = Files.readString(tokenFile);
        return token.strip();
    }

    public static void main(String[] args) throws IOException {
        String token = getOAuthToken();
        MyGithub my = new MyGithub(token);
        System.out.println("Logged in as " + my.getGithubName());
        System.out.println("Day with the most commits: " + my.getMostPopularDay());
        System.out.println("Month with the most commits: " + my.getMostPopularMonth());
        System.out.println("Average time between commits: " + my.getAverageTimeBetweenCommits());
        System.out.println("Average number of open issues: " + my.getAverageOpenIssues());
        System.out.println("Average pull request open time: " + my.getAveragePrOpenTime());
        System.out.println("Average number of collaborators: " + my.getAverageCollaborators());
    }
}