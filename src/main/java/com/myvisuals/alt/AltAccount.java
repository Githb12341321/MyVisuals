package com.myvisuals.alt;

import java.util.Objects;

public class AltAccount {

    private String username;
    private long addedAt;
    private long lastUsed;

    public AltAccount() {
    }

    public AltAccount(String username) {
        this.username = username;
        this.addedAt = System.currentTimeMillis();
        this.lastUsed = System.currentTimeMillis();
    }

    public AltAccount(String username, long addedAt, long lastUsed) {
        this.username = username;
        this.addedAt = addedAt;
        this.lastUsed = lastUsed;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(long addedAt) {
        this.addedAt = addedAt;
    }

    public long getLastUsed() {
        return lastUsed;
    }

    public void setLastUsed(long lastUsed) {
        this.lastUsed = lastUsed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AltAccount that = (AltAccount) o;
        return Objects.equals(username != null ? username.toLowerCase() : null,
                that.username != null ? that.username.toLowerCase() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username != null ? username.toLowerCase() : "");
    }
}
