package ru.university.quizbot.session;

import ru.university.quizbot.game.QuizGame;

public class UserSession {

    private final long chatId;
    private final QuizGame game;

    private int totalGamesPlayed;
    private int totalWordsAccepted;
    private int bestScore;

    public UserSession(long chatId) {
        this.chatId = chatId;
        this.game = new QuizGame();
        this.totalGamesPlayed = 0;
        this.totalWordsAccepted = 0;
        this.bestScore = 0;
    }

    public void finishGame() {
        int sessionScore = game.getScore();
        if (sessionScore > 0) {
            totalGamesPlayed++;
            totalWordsAccepted += sessionScore;
            if (sessionScore > bestScore) {
                bestScore = sessionScore;
            }
        }
        game.stop();
    }

    public long getChatId() { return chatId; }
    public QuizGame getGame() { return game; }
    public int getTotalGamesPlayed() { return totalGamesPlayed; }
    public int getTotalWordsAccepted() { return totalWordsAccepted; }
    public int getBestScore() { return bestScore; }
}