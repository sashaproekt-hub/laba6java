package ru.university.quizbot.session;

import java.util.HashMap;

/**
 * SessionManager — управляет всеми сессиями пользователей.
 * Использует HashMap<chatId, UserSession> для хранения.
 * Поддерживает многопользовательский режим.
 */
public class SessionManager {

    // HashMap: chatId -> UserSession (у каждого пользователя своя независимая сессия)
    private final HashMap<Long, UserSession> sessions = new HashMap<>();

    /**
     * Возвращает сессию пользователя, создаёт новую если её нет.
     */
    public UserSession getOrCreate(long chatId) {
        sessions.putIfAbsent(chatId, new UserSession(chatId));
        return sessions.get(chatId);
    }

    /**
     * Возвращает количество активных пользователей (у кого сейчас идёт игра).
     */
    public long getActiveUsersCount() {
        return sessions.values().stream()
                .filter(s -> s.getGame().isActive())
                .count();
    }
}