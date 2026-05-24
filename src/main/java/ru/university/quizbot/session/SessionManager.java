package ru.university.quizbot.session;

import java.util.HashMap;

public class SessionManager {

    private final HashMap<Long, UserSession> sessions = new HashMap<>();

    public UserSession getOrCreate(long chatId) {
        sessions.putIfAbsent(chatId, new UserSession(chatId));
        return sessions.get(chatId);
    }

    public long getActiveUsersCount() {
        return sessions.values().stream()
                .filter(s -> s.getGame().isActive())
                .count();
    }
}

