package ru.university.quizbot.session;

import ru.university.quizbot.game.QuizGame;

/**
 * UserSession — связывает пользователя с его игрой и хранит персональную статистику.
 */
public class UserSession {

    private final long chatId;
    private final QuizGame game;

    // Общая статистика пользователя (накапливается между играми)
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

    /**
     * Завершает текущую игру и обновляет общую статистику.
     */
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