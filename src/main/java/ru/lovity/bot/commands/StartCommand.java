package ru.lovity.bot.commands;

import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardRemove;

import ru.lovity.bot.telegram.Keyboard;
import ru.lovity.bot.core.Paths;
import ru.lovity.bot.model.*;
import ru.lovity.bot.service.ProfileFinder;
import ru.lovity.bot.storage.S3StorageService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class StartCommand implements Command {

    private static final Logger log =
            LoggerFactory.getLogger(StartCommand.class);

    private final Map<String, UserSession> sessions =
            new HashMap<>();

    private final ProfileFinder profileFinder;

    private final List<String> questions =
            new ArrayList<>();

    private final List<String[]> answerOptions =
            new ArrayList<>();

    private final JsonWriter jsonWriter =
            new JsonWriter();

    private final Keyboard replyKeyboard =
            new Keyboard();

    private final String pathProfils =
            Paths.PATH_RESOURCES + "profils.json";

    private final TelegramClient api;

    private final S3StorageService storage =
            new S3StorageService();

    public StartCommand(TelegramClient api)
            throws IOException {

        this.api = api;

        profileFinder = new ProfileFinder(
                Paths.PATH_RESOURCES + "profils.json"
        );

        String pathAnketa1 =
                Paths.PATH_RESOURCES + "anketa1.txt";

        String pathAnketa2 =
                Paths.PATH_RESOURCES + "anketa2.txt";

        String[] files = {
                pathAnketa1,
                pathAnketa2
        };

        for (String path : files) {

            AnketaParser parser = new AnketaParser(path);

            try {
                while (parser.hasNextLine()) {

                    String inputLine = parser.nextLine();

                    if (inputLine.isBlank()) {
                        continue;
                    }

                    if (inputLine.equals(
                            "Давай создадим тебе профиль!!!")) {
                        continue;
                    }

                    if (inputLine.equals(
                            "Теперь я задам тебе несколько вопросов по которым я смогу(ну прям сейчас не смогу) подобрать тебе партнера!!!")) {
                        continue;
                    }

                    if (inputLine.equals(
                            "5. Потом сюда добавим возможность загружать фото.")) {
                        continue;
                    }

                    questions.add(inputLine);
                }

            } finally {
                parser.close();
            }
        }

        String pathAnswers =
                Paths.PATH_RESOURCES + "answers.txt";

        AnketaParser answerParser =
                new AnketaParser(pathAnswers);

        try {
            while (answerParser.hasNextLine()) {

                String line = answerParser.nextLine();

                if (line.equals("-")) {
                    answerOptions.add(new String[0]);
                } else {
                    answerOptions.add(line.split(";"));
                }
            }

        } finally {
            answerParser.close();
        }
    }

    @Override
    public String getName() {
        return "/start";
    }

    @Override
    public void execute(
            String userId,
            ConsoleWriter print
    ) throws Exception {

        if (profileFinder.getProfileById(userId) != null) {
            print.output(userId, "У вас уже есть профиль!");
            return;
        }

        if (questions.isEmpty()) {
            print.output(userId, "Вопросы не найдены!");
            return;
        }

        log.info(
                "Пользователь {} начал заполнение анкеты",
                userId
        );

        sessions.put(userId, new UserSession());

        print.output(
                userId,
                "Давай создадим тебе профиль!!!"
        );

        print.output(userId, questions.get(0));
    }

    @Override
    public boolean hasSession(String userId) {
        return sessions.containsKey(userId);
    }

    @Override
    public void handleAnswer(
            String userId,
            String answer,
            ConsoleWriter print
    ) throws Exception {

        UserSession session = sessions.get(userId);

        if (session == null) {
            print.output(userId, "Сначала отправь /start");
            return;
        }

        // Если вопросы закончились, ждём фотографию
        if (session.isAwaitingPhoto()) {
            print.output(
                    userId,
                    "Теперь отправь фотографию для анкеты."
            );
            return;
        }

        log.info(
                "Пользователь {} ответил на вопрос {}",
                userId,
                session.getQuestionIndex() + 1
        );

        int index = session.getQuestionIndex();

        String inputLine = questions.get(index);

        if (inputLine.equals("1. Как тебя зовут?")) {

            session.getAnswers().put("id", userId);
            session.getAnswers().put("name", answer);

        } else if (inputLine.equals(
                "2. Какого вы пола пол М/Ж?")) {

            session.getAnswers().put("gender", answer);

        } else if (inputLine.equals(
                "3. Сколько вам лет?")) {

            session.getAnswers().put("age", answer);

        } else if (inputLine.equals(
                "4. Скажите пару слов о себе.")) {

            session.getAnswers().put("information", answer);

        } else {

            int number = session.nextQuestionNumber();

            session.getAnswers().put(
                    String.valueOf(number),
                    answer
            );
        }

        session.nextQuestion();

        // Все вопросы отвечены — просим фотографию
        if (session.getQuestionIndex() >= questions.size()) {

            session.setAwaitingPhoto(true);

            print.outputWithKeyboard(
                    userId,
                    "Все вопросы заполнены! Теперь отправь свою фотографию.",
                    new ReplyKeyboardRemove(true)
            );

            return;
        }

        int nextIndex = session.getQuestionIndex();

        String nextQuestion = questions.get(nextIndex);

        String[] options = answerOptions.get(nextIndex);

        if (options.length > 0) {

            print.outputWithKeyboard(
                    userId,
                    nextQuestion,
                    replyKeyboard.createKeyboard(options)
            );

        } else {

            print.outputWithKeyboard(
                    userId,
                    nextQuestion,
                    new ReplyKeyboardRemove(true)
            );
        }
    }

    @Override
    public void handlePhoto(
            String userId,
            String photoFileId,
            ConsoleWriter print
    ) throws Exception {

        UserSession session = sessions.get(userId);

        if (session == null || !session.isAwaitingPhoto()) {

            print.output(
                    userId,
                    "Сначала ответь на вопросы анкеты."
            );

            return;
        }

        File downloadedFile = null;

        try {

            print.output(userId, "Загружаю фотографию...");

            // Получаем информацию о фотографии в Telegram
            GetFile getFile = new GetFile(photoFileId);

            org.telegram.telegrambots.meta.api.objects.File telegramFile =
                    api.execute(getFile);

            // Скачиваем фотографию во временный файл
            downloadedFile = api.downloadFile(telegramFile);

            String safeUserId = userId.replace(":", "_");

            String photoKey =
                    "profiles/" + safeUserId + "/photo.jpg";

            // Загружаем фотографию в Yandex
            storage.uploadPhoto(downloadedFile, photoKey);

            // Сохраняем анкету и ключ фотографии через Hibernate
            jsonWriter.save(
                    session.getAnswers(),
                    pathProfils,
                    photoKey
            );

            sessions.remove(userId);

            log.info(
                    "Пользователь {} завершил заполнение анкеты",
                    userId
            );

            print.outputWithKeyboard(
                    userId,
                    "Профиль успешно сохранён!\n" +
                            "Начни просмотр анкет - /view",
                    new ReplyKeyboardRemove(true)
            );

        } catch (Exception e) {

            log.error(
                    "Не удалось обработать фотографию пользователя {}",
                    userId,
                    e
            );

            print.output(
                    userId,
                    "Не удалось загрузить фотографию. Попробуй ещё раз."
            );

        } finally {

            // Удаляем временный файл
            if (downloadedFile != null
                    && downloadedFile.exists()) {

                if (!downloadedFile.delete()) {
                    log.warn(
                            "Не удалось удалить временный файл {}",
                            downloadedFile.getAbsolutePath()
                    );
                }
            }
        }
    }
}
