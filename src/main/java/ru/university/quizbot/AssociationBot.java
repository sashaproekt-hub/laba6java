package ru.university.quizbot;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import ru.university.quizbot.config.BotConfig;
import ru.university.quizbot.game.QuizGame;
import ru.university.quizbot.session.SessionManager;
import ru.university.quizbot.session.UserSession;

import java.util.List;

/**
 * Главный класс бота — получает сообщения от Telegram и маршрутизирует их.
 */
public class AssociationBot implements LongPollingSingleThreadUpdateConsumer {

    private final TelegramClient telegramClient;
    private final SessionManager sessionManager;

    public AssociationBot() {
        this.telegramClient = new OkHttpTelegramClient(BotConfig.BOT_TOKEN);
        this.sessionManager = new SessionManager();
        registerCommands();
        System.out.println("🤖 AssociationBot инициализирован");
    }

    /**
     * Регистрирует список команд в меню Telegram (кнопка "/" в чате).
     */
    private void registerCommands() {
        List<BotCommand> commands = List.of(
                new BotCommand("start", "Начало работы и описание игры"),
                new BotCommand("quiz",  "Начать новую игру"),
                new BotCommand("stop",  "Закончить текущую игру"),
                new BotCommand("stats", "Моя статистика"),
                new BotCommand("hint",  "Подсказка по текущему слову"),
                new BotCommand("help",  "Правила игры")
        );

        try {
            telegramClient.execute(new SetMyCommands(commands, null, null));
            System.out.println("✅ Меню команд зарегистрировано");
        } catch (TelegramApiException e) {
            System.err.println("❌ Не удалось зарегистрировать команды: " + e.getMessage());
        }
    }

    @Override
    public void consume(Update update) {
        // Обрабатываем только текстовые сообщения
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        String text = update.getMessage().getText().trim();
        long chatId = update.getMessage().getChatId();
        String userName = update.getMessage().getFrom().getFirstName();

        System.out.println("[LOG] Сообщение от " + userName + " (chatId=" + chatId + "): " + text);

        UserSession session = sessionManager.getOrCreate(chatId);
        String response;

        try {
            // Обработка команд
            switch (text.toLowerCase()) {
                case "/start":
                    response = handleStart(userName);
                    break;
                case "/quiz":
                    response = handleQuiz(session);
                    break;
                case "/stop":
                    response = handleStop(session);
                    break;
                case "/stats":
                    response = handleStats(session, userName);
                    break;
                case "/help":
                    response = handleHelp();
                    break;
                case "/hint":
                    response = handleHint(session);
                    break;
                default:
                    // Не команда — значит это ответ в игре
                    response = handleAnswer(session, text);
                    break;
            }

            sendText(chatId, response);

        } catch (Exception e) {
            System.err.println("❌ Ошибка обработки сообщения от chatId=" + chatId + ": " + e.getMessage());
            e.printStackTrace();
            sendText(chatId, "⚠️ Произошла ошибка. Попробуйте ещё раз или напишите /start");
        }
    }

    // ---- Обработчики команд ----

    private String handleStart(String userName) {
        return "👋 Привет, " + userName + "!\n\n" +
                "Добро пожаловать в игру *Ассоциативная цепочка*! 🔗\n\n" +
                "Я называю слово — ты продолжаешь цепочку ассоциаций.\n" +
                "Каждое твоё слово должно быть уникальным!\n\n" +
                "📌 Команды:\n" +
                "/quiz — начать игру\n" +
                "/stop — закончить текущую игру\n" +
                "/stats — твоя статистика\n" +
                "/hint — подсказка (примеры ассоциаций)\n" +
                "/help — помощь";
    }

    private String handleQuiz(UserSession session) {
        QuizGame game = session.getGame();

        // Если игра уже идёт — предупреждаем
        if (game.isActive()) {
            return "🎮 Игра уже идёт!\n\n" +
                    "Текущее слово: *" + game.getCurrentWord() + "*\n" +
                    "Введи своё слово-ассоциацию.\n" +
                    "Чтобы закончить — напиши /stop";
        }

        String startWord = game.start();
        return "🎮 Игра началась!\n\n" +
                "Я начинаю цепочку словом:\n" +
                "➡️ *" + startWord + "*\n\n" +
                "Введи своё слово-ассоциацию!\n" +
                "(Подсказка: /hint, Стоп: /stop)";
    }

    private String handleStop(UserSession session) {
        QuizGame game = session.getGame();

        if (!game.isActive()) {
            return "🤷 Сейчас нет активной игры. Начни с /quiz!";
        }

        int finalScore = game.getScore();
        String chainStr = String.join(" → ", game.getChain());
        session.finishGame();

        return "🏁 Игра завершена!\n\n" +
                "📝 Твоя цепочка:\n" + chainStr + "\n\n" +
                "✅ Принято слов: *" + finalScore + "*\n\n" +
                "Начать заново: /quiz\n" +
                "Посмотреть статистику: /stats";
    }

    private String handleStats(UserSession session, String userName) {
        return "📊 Статистика " + userName + ":\n\n" +
                "🎮 Игр сыграно: " + session.getTotalGamesPlayed() + "\n" +
                "✅ Всего слов принято: " + session.getTotalWordsAccepted() + "\n" +
                "🏆 Рекорд (слов за игру): " + session.getBestScore() + "\n\n" +
                (session.getGame().isActive()
                        ? "⚡ Сейчас идёт игра | Слов: " + session.getGame().getScore()
                        : "Начать игру: /quiz");
    }

    private String handleHelp() {
        return "ℹ️ *Как играть?*\n\n" +
                "1. Напиши /quiz — бот даст первое слово\n" +
                "2. Отвечай своим словом-ассоциацией\n" +
                "3. Каждое слово должно быть уникальным\n" +
                "4. Слова можно вводить только буквами\n" +
                "5. /stop — завершить игру и увидеть цепочку\n\n" +
                "📌 Команды:\n" +
                "/quiz — начать игру\n" +
                "/stop — закончить игру\n" +
                "/stats — статистика\n" +
                "/hint — подсказка";
    }

    private String handleHint(UserSession session) {
        QuizGame game = session.getGame();

        if (!game.isActive()) {
            return "💡 Сначала начни игру командой /quiz!";
        }

        return "💡 Текущее слово: *" + game.getCurrentWord() + "*\n\n" +
                "Примеры ассоциаций — любые слова, которые ты связываешь с этим словом!\n" +
                "Например, к слову \"книга\" подойдут: страница, чтение, библиотека...\n\n" +
                "Введи своё слово! 🎯";
    }

    private String handleAnswer(UserSession session, String text) {
        QuizGame game = session.getGame();

        if (!game.isActive()) {
            return "🤷 Сейчас нет активной игры.\n" +
                    "Напиши /quiz чтобы начать!";
        }

        QuizGame.MoveResult result = game.processAnswer(text);

        switch (result.getType()) {
            case ACCEPTED:
                String chainPreview = String.join(" → ", result.getChain());
                return "✅ Принято! Счёт: *" + result.getScore() + "*\n\n" +
                        "🔗 Цепочка:\n" + chainPreview + "\n\n" +
                        "Следующее слово-ассоциация?";

            case DUPLICATE:
                return "❌ Слово *\"" + result.getWord() + "\"* уже было в цепочке!\n\n" +
                        "Попробуй другое слово.\n" +
                        "Текущее слово: *" + game.getCurrentWord() + "*";

            case INVALID_FORMAT:
                return "⚠️ Неверный формат!\n\n" +
                        "Вводи только одно слово, состоящее только из букв.\n" +
                        "Например: *солнце* или *радость*";

            case NOT_STARTED:
                return "🤷 Игра не запущена. Напиши /quiz!";

            default:
                return "🤔 Что-то пошло не так. Попробуй ещё раз.";
        }
    }

    // ---- Вспомогательный метод отправки сообщений ----

    private void sendText(long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .parseMode("Markdown")
                .build();

        try {
            telegramClient.execute(message);
            System.out.println("[LOG] Сообщение отправлено chatId=" + chatId);
        } catch (TelegramApiException e) {
            System.err.println("❌ Ошибка отправки сообщения chatId=" + chatId + ": " + e.getMessage());
        }
    }
}