package com.angelbroking.config;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class UserStorage {

    private final ConcurrentMap<String, String> userMap = new ConcurrentHashMap<>();

    public void addUser(String sessionId, String username) {
        userMap.put(sessionId, username);
    }

    public String getUser(String sessionId) {
        return userMap.get(sessionId);
    }

    public void removeUser(String sessionId) {
        userMap.remove(sessionId);
    }

    public ConcurrentMap<String, String> getUsers() {
        return userMap;
    }
}
