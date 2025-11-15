package com.collaborator.controller;

import com.collaborator.dto.Message;
import com.collaborator.model.Session;
import com.collaborator.model.User;
import com.collaborator.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class CollaborationController {

    @Autowired
    private SessionService sessionService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/join")
    @SendTo("/topic/session")
    public Message joinSession(Message message) {
        String sessionId = sessionService.getOrCreateSession();
        User user = sessionService.addUserToSession(sessionId, message.getUserName());
        
        Session session = sessionService.getSession(sessionId);
        
        Message response = new Message();
        response.setType("USER_JOINED");
        response.setSessionId(sessionId);
        response.setUserId(user.getId());
        response.setUserName(user.getName());
        
        // Include all current users
        List<Message.UserInfo> users = session.getUsers().stream()
                .map(u -> new Message.UserInfo(u.getId(), u.getName(), u.getSelectedNumber()))
                .collect(Collectors.toList());
        response.setUsers(users);
        
        // Include all current selections
        response.setAllSelections(session.getUserSelections());
        
        // Include current flip state
        response.setVotesRevealed(session.isVotesRevealed());
        
        return response;
    }

    @MessageMapping("/select")
    @SendTo("/topic/session")
    public Message selectNumber(Message message) {
        System.out.println("SELECT - userId: " + message.getUserId() + 
                          ", userName: " + message.getUserName() + 
                          ", number: " + message.getSelectedNumber());
        
        sessionService.updateUserSelection(
            message.getSessionId(),
            message.getUserId(),
            message.getSelectedNumber()
        );
        
        Session session = sessionService.getSession(message.getSessionId());
        
        System.out.println("All selections after update: " + session.getUserSelections());
        
        Message response = new Message();
        response.setType("NUMBER_SELECTED");
        response.setSessionId(message.getSessionId());
        response.setUserId(message.getUserId());
        response.setUserName(message.getUserName());
        response.setSelectedNumber(message.getSelectedNumber());
        response.setAllSelections(session.getUserSelections());
        
        // Include all current users
        List<Message.UserInfo> users = session.getUsers().stream()
                .map(u -> new Message.UserInfo(u.getId(), u.getName(), u.getSelectedNumber()))
                .collect(Collectors.toList());
        response.setUsers(users);
        
        return response;
    }

    @MessageMapping("/flip")
    @SendTo("/topic/session")
    public Message flipVotes(Message message) {
        Session session = sessionService.getSession(message.getSessionId());
        if (session != null) {
            // Toggle the flip state
            boolean newState = !session.isVotesRevealed();
            session.setVotesRevealed(newState);
            
            Message response = new Message();
            response.setType("VOTES_FLIPPED");
            response.setSessionId(message.getSessionId());
            response.setVotesRevealed(newState);
            
            // Include all current users
            List<Message.UserInfo> users = session.getUsers().stream()
                    .map(u -> new Message.UserInfo(u.getId(), u.getName(), u.getSelectedNumber()))
                    .collect(Collectors.toList());
            response.setUsers(users);
            response.setAllSelections(session.getUserSelections());
            
            return response;
        }
        return null;
    }

    @MessageMapping("/leave")
    public void leaveSession(Message message) {
        sessionService.removeUserFromSession(message.getSessionId(), message.getUserId());
        
        Session session = sessionService.getSession(message.getSessionId());
        if (session != null) {
            Message response = new Message();
            response.setType("USER_LEFT");
            response.setSessionId(message.getSessionId());
            response.setUserId(message.getUserId());
            
            List<Message.UserInfo> users = session.getUsers().stream()
                    .map(u -> new Message.UserInfo(u.getId(), u.getName(), u.getSelectedNumber()))
                    .collect(Collectors.toList());
            response.setUsers(users);
            response.setAllSelections(session.getUserSelections());
            
            messagingTemplate.convertAndSend("/topic/session", response);
        }
    }
}

