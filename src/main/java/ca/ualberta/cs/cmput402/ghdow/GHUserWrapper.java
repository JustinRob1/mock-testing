package ca.ualberta.cs.cmput402.ghdow;

import org.kohsuke.github.GHUser;

public class GHUserWrapper {
    private final GHUser user;

    public GHUserWrapper(GHUser user) {
        this.user = user;
    }

    public GHUser getGHUser() {
        return user;
    }
}