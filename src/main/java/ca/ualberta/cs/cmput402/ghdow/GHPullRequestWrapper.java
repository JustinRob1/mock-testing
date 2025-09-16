package ca.ualberta.cs.cmput402.ghdow;

import org.kohsuke.github.GHPullRequest;

import java.io.IOException;
import java.util.Date;

public class GHPullRequestWrapper {
    private final GHPullRequest pullRequest;

    public GHPullRequestWrapper(GHPullRequest pullRequest) {
        this.pullRequest = pullRequest;
    }

    public Date getCreatedAt() throws IOException {
        return pullRequest.getCreatedAt();
    }

    public Date getClosedAt() {
        return pullRequest.getClosedAt();
    }
}