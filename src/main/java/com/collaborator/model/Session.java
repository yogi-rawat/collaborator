package com.collaborator.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class Session {
    private String sessionId;
    private Map<String, User> users;
    private Map<String, Integer> userSelections; // userId -> selected number
    private boolean votesRevealed;

    public Session(String sessionId) {
        this.sessionId = sessionId;
        this.users = new ConcurrentHashMap<>();
        this.userSelections = new ConcurrentHashMap<>();
        this.votesRevealed = false;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void addUser(User user) {
        users.put(user.getId(), user);
    }

    public void removeUser(String userId) {
        users.remove(userId);
        userSelections.remove(userId);
    }

    public List<User> getUsers() {
        return new ArrayList<>(users.values());
    }

    public void setUserSelection(String userId, Integer number) {
        userSelections.put(userId, number);
        if (users.containsKey(userId)) {
            users.get(userId).setSelectedNumber(number);
        }
    }

    public Map<String, Integer> getUserSelections() {
        return new ConcurrentHashMap<>(userSelections);
    }

    public boolean isEmpty() {
        return users.isEmpty();
    }

    public boolean isVotesRevealed() {
        return votesRevealed;
    }

    public void setVotesRevealed(boolean votesRevealed) {
        this.votesRevealed = votesRevealed;
    }
}

