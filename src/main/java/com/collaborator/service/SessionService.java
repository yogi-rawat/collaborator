package com.collaborator.service;

import com.collaborator.model.Session;
import com.collaborator.model.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private static final String DEFAULT_SESSION_ID = "default-session";

    public String getOrCreateSession() {
        // Check if default session exists and has users
        Session existingSession = sessions.get(DEFAULT_SESSION_ID);
        if (existingSession != null && !existingSession.isEmpty()) {
            return DEFAULT_SESSION_ID;
        }
        
        // Create new session if none exists
        if (existingSession == null) {
            sessions.put(DEFAULT_SESSION_ID, new Session(DEFAULT_SESSION_ID));
        }
        
        return DEFAULT_SESSION_ID;
    }

    public Session getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public User addUserToSession(String sessionId, String userName) {
        Session session = sessions.get(sessionId);
        if (session == null) {
            session = new Session(sessionId);
            sessions.put(sessionId, session);
        }

        // Check for duplicate names and make unique
        String uniqueUserName = makeUserNameUnique(session, userName);
        
        String userId = UUID.randomUUID().toString();
        User user = new User(userId, uniqueUserName);
        session.addUser(user);
        return user;
    }

    private String makeUserNameUnique(Session session, String userName) {
        List<User> existingUsers = session.getUsers();
        String baseName = userName.trim();
        String uniqueName = baseName;
        int counter = 1;
        
        // Check if name already exists
        final String currentName = uniqueName;
        boolean nameExists = existingUsers.stream()
                .anyMatch(u -> u.getName().equals(currentName));
        
        // If name exists, append a number to make it unique
        while (nameExists) {
            counter++;
            uniqueName = baseName + " (" + counter + ")";
            final String checkName = uniqueName;
            nameExists = existingUsers.stream()
                    .anyMatch(u -> u.getName().equals(checkName));
        }
        
        return uniqueName;
    }

    public void removeUserFromSession(String sessionId, String userId) {
        Session session = sessions.get(sessionId);
        if (session != null) {
            session.removeUser(userId);
            if (session.isEmpty()) {
                sessions.remove(sessionId);
            }
        }
    }

    public void updateUserSelection(String sessionId, String userId, Integer number) {
        Session session = sessions.get(sessionId);
        if (session != null) {
            session.setUserSelection(userId, number);
        }
    }
}

