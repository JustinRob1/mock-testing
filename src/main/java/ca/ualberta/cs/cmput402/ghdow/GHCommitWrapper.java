package ca.ualberta.cs.cmput402.ghdow;

import org.kohsuke.github.GHCommit;

import java.io.IOException;
import java.util.Date;

public class GHCommitWrapper {
    protected GHCommit ghCommit;

    public GHCommitWrapper(GHCommit ghCommit) {
        this.ghCommit = ghCommit;
    }

    public Date getCommitDate() throws IOException {
        return ghCommit.getCommitDate();
    }
}