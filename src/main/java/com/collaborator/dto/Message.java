package com.collaborator.dto;

import java.util.Map;

public class Message {
    private String type;
    private String sessionId;
    private String userId;
    private String userName;
    private Integer selectedNumber;
    private Map<String, Integer> allSelections;
    private java.util.List<UserInfo> users;
    private Boolean votesRevealed;

    public Message() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getSelectedNumber() {
        return selectedNumber;
    }

    public void setSelectedNumber(Integer selectedNumber) {
        this.selectedNumber = selectedNumber;
    }

    public Map<String, Integer> getAllSelections() {
        return allSelections;
    }

    public void setAllSelections(Map<String, Integer> allSelections) {
        this.allSelections = allSelections;
    }

    public java.util.List<UserInfo> getUsers() {
        return users;
    }

    public void setUsers(java.util.List<UserInfo> users) {
        this.users = users;
    }

    public Boolean getVotesRevealed() {
        return votesRevealed;
    }

    public void setVotesRevealed(Boolean votesRevealed) {
        this.votesRevealed = votesRevealed;
    }

    public static class UserInfo {
        private String id;
        private String name;
        private Integer selectedNumber;

        public UserInfo() {
        }

        public UserInfo(String id, String name, Integer selectedNumber) {
            this.id = id;
            this.name = name;
            this.selectedNumber = selectedNumber;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getSelectedNumber() {
            return selectedNumber;
        }

        public void setSelectedNumber(Integer selectedNumber) {
            this.selectedNumber = selectedNumber;
        }
    }
}

