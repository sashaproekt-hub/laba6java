package ru.university.quizbot.game;

import java.util.*;

/**
 * QuizGame — логика одной викторины (ассоциативная цепочка).
 * Ничего не знает о пользователях, статистике или Telegram.
 */
public class QuizGame {

    // Начальные слова для старта цепочки
    private static final List<String> STARTER_WORDS = Arrays.asList(
            "книга", "огонь", "вода", "небо", "лес",
            "город", "зима", "музыка", "время", "море",
            "свет", "сон", "путь", "дом", "слово"
    );

    // HashMap: слово -> список возможных ассоциаций (для подсказок и проверки смысла)
    // В данной игре принимаем любое слово, но используем для подсказок
    private final HashMap<String, List<String>> associationHints;

    // Текущая цепочка слов в этой игре
    private final LinkedList<String> chain;

    // Set для быстрой проверки уникальности слов в цепочке
    private final HashSet<String> usedWords;

    private boolean isActive;
    private int score;

    public QuizGame() {
        this.chain = new LinkedList<>();
        this.usedWords = new HashSet<>();
        this.isActive = false;
        this.score = 0;
        this.associationHints = buildHints();
    }

    /**
     * Начинает новую игру — выбирает случайное стартовое слово.
     * @return стартовое слово
     */
    public String start() {
        chain.clear();
        usedWords.clear();
        score = 0;
        isActive = true;

        Random random = new Random();
        String startWord = STARTER_WORDS.get(random.nextInt(STARTER_WORDS.size()));
        chain.add(startWord);
        usedWords.add(startWord.toLowerCase());

        return startWord;
    }

    /**
     * Обрабатывает ответ пользователя.
     * @param userWord слово, введённое пользователем
     * @return результат хода
     */
    public MoveResult processAnswer(String userWord) {
        if (!isActive) {
            return MoveResult.notStarted();
        }

        String normalized = userWord.trim().toLowerCase();

        // Проверка: слово уже было в цепочке?
        if (usedWords.contains(normalized)) {
            return MoveResult.duplicate(userWord, chain);
        }

        // Проверка: слово не пустое и состоит только из букв?
        if (!normalized.matches("[а-яёa-z]+")) {
            return MoveResult.invalidFormat();
        }

        // Слово принято — добавляем в цепочку
        chain.add(userWord.trim());
        usedWords.add(normalized);
        score++;

        return MoveResult.accepted(userWord.trim(), chain, score);
    }

    /**
     * Останавливает текущую игру.
     */
    public void stop() {
        isActive = false;
    }

    public boolean isActive() {
        return isActive;
    }

    public int getScore() {
        return score;
    }

    public String getCurrentWord() {
        return chain.isEmpty() ? "" : chain.getLast();
    }

    public LinkedList<String> getChain() {
        return new LinkedList<>(chain);
    }

    // Строим HashMap с подсказками ассоциаций
    private HashMap<String, List<String>> buildHints() {
        HashMap<String, List<String>> hints = new HashMap<>();
        hints.put("книга", Arrays.asList("страница", "чтение", "знания", "библиотека", "автор"));
        hints.put("огонь", Arrays.asList("пожар", "тепло", "свет", "костёр", "дым"));
        hints.put("вода", Arrays.asList("река", "море", "дождь", "рыба", "жажда"));
        hints.put("небо", Arrays.asList("облака", "звёзды", "птицы", "синий", "солнце"));
        hints.put("лес", Arrays.asList("деревья", "грибы", "животные", "тишина", "охота"));
        return hints;
    }

    // ---- Вспомогательный класс результата хода ----

    public static class MoveResult {
        public enum Type { ACCEPTED, DUPLICATE, INVALID_FORMAT, NOT_STARTED }

        private final Type type;
        private final String word;
        private final List<String> chain;
        private final int score;

        private MoveResult(Type type, String word, List<String> chain, int score) {
            this.type = type;
            this.word = word;
            this.chain = chain;
            this.score = score;
        }

        public static MoveResult accepted(String word, List<String> chain, int score) {
            return new MoveResult(Type.ACCEPTED, word, new ArrayList<>(chain), score);
        }

        public static MoveResult duplicate(String word, List<String> chain) {
            return new MoveResult(Type.DUPLICATE, word, new ArrayList<>(chain), 0);
        }

        public static MoveResult invalidFormat() {
            return new MoveResult(Type.INVALID_FORMAT, null, null, 0);
        }

        public static MoveResult notStarted() {
            return new MoveResult(Type.NOT_STARTED, null, null, 0);
        }

        public Type getType() { return type; }
        public String getWord() { return word; }
        public List<String> getChain() { return chain; }
        public int getScore() { return score; }
    }
}