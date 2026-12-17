package ru.lovity.bot.commands;

import com.google.gson.JsonObject;

import ru.lovity.bot.core.Paths;
import ru.lovity.bot.model.ConsoleWriter;
import ru.lovity.bot.model.LikeManager;
import ru.lovity.bot.model.Match;
import ru.lovity.bot.model.ViewSession;
import ru.lovity.bot.model.ProfileIds;
import ru.lovity.bot.service.ProfileFinder;
import ru.lovity.bot.telegram.Keyboard;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import ru.lovity.bot.storage.S3StorageService;

public class ViewCommand implements Command {
    private static final Logger log =
            LoggerFactory.getLogger(ViewCommand.class);

    private final String pathProfils =
            Paths.PATH_RESOURCES
                    + "profils.json";

    private final ProfileFinder profileFinder;
    private final ProfileIds profileIds;
    private final Match match;
    private final LikeManager likeManager;
    private final S3StorageService storage =
            new S3StorageService();
    private final Map<String, ViewSession> sessions =
            new HashMap<>();

    private final Map<String, String[]> results =
            new HashMap<>();

    private final Keyboard keyboard = new Keyboard();

    public ViewCommand() throws IOException {
        profileFinder = new ProfileFinder(pathProfils);
        profileIds = new ProfileIds(pathProfils);
        match = new Match();
        likeManager = new LikeManager(profileFinder);
    }

    @Override
    public String getName() {
        return "/view";
    }

    @Override
    public boolean hasSession(String userId) {
        return sessions.containsKey(userId)
                || likeManager.hasSession(userId);
    }

    @Override
    public void execute(String userId, ConsoleWriter print)
            throws Exception {

        JsonObject userProfile =
                profileFinder.getProfileById(userId);

        if (userProfile == null) {
            print.output(userId, "Сначала создай профиль!");
            return;
        }

        String[] allIds = profileIds.getIds();

        String[] ids = new String[100];
        int[] scores = new int[100];
        int count = 0;

        for (int i = 0; i < allIds.length; i++) {

            String otherId = allIds[i];

            if (otherId.equals(userId)) {
                continue;
            }

            JsonObject profile =
                    profileFinder.getProfileById(otherId);

            if (profile == null) {
                continue;
            }

            int score =
                    match.ifMatch(userProfile, profile);

            if (score == -1) {
                continue;
            }

            if (count == ids.length) {
                ids = Arrays.copyOf(ids, ids.length * 2);
                scores = Arrays.copyOf(
                        scores, scores.length * 2);
            }

            ids[count] = otherId;
            scores[count] = score;
            count++;
        }

        if (count == 0) {
            print.output(userId, "Других анкет пока нет.");
            return;
        }

        quickSort(ids, scores, 0, count - 1);

        ViewSession session =
                new ViewSession(ids, scores, count);

        log.info("Пользователь {} начал просмотр анкет", userId);

        sessions.put(userId, session);

        results.remove(userId);
        likeManager.startViewing(userId);
        print.output(userId, "Просмотр анкет начат!");

        showCurrentProfile(userId, print);
    }

    @Override
    public boolean hasIncomingSession(String userId) {
        return likeManager.hasSession(userId);
    }

    @Override
    public void handleAnswer(String userId, String text,
                             ConsoleWriter print) throws Exception {

        ViewSession session = sessions.get(userId);

        if (likeManager.hasSession(userId)) {
            likeManager.handleAnswer(userId, text, print);
            return;
        }

        if (session == null) {
            print.output(userId, "Сначала отправь /view");
            return;
        }

        String answer = text.trim().toLowerCase();

        if (answer.equals("stop")) {
            finish(userId, session, print);
            return;
        }

        if (answer.equals("like")) {

            String likedId =
                    session.getIds()[session.getIndex()];

            session.addLike(likedId);

            log.info("Пользователь {} поставил лайк анкете {}",
                    userId, likedId);
        } else if (!answer.equals("skip")) {

            print.output(userId,
                    "Напиши like, skip или stop.");
            return;
        }
        if (answer.equals("skip")) {
            log.info("Пользователь {} пропустил анкету {}",
                    userId,
                    session.getIds()[session.getIndex()]);
        }

        session.nextProfile();

        if (session.getIndex() >= session.getCount()) {
            finish(userId, session, print);
            return;
        }

        showCurrentProfile(userId, print);
    }


    private void showCurrentProfile(
            String userId,
            ConsoleWriter print
    ) throws Exception {

        ViewSession session = sessions.get(userId);

        String id = session.getIds()[session.getIndex()];

        log.info("Пользователю {} показана анкета {}", userId, id);

        String profileText;

        try {
            profileText = profileFinder.profilForUser(id);
        } catch (Exception e) {
            log.error("Не удалось получить анкету {}", id, e);
            throw e;
        }

        int score = session.getScores()[session.getIndex()];

        String caption =
                "💯 Совпадение: " + score + "%\n\n"
                        + profileText;

        String photoKey = profileFinder.getPhotoKey(id);

        if (photoKey == null || photoKey.isBlank()) {

            print.outputWithKeyboard(
                    userId,
                    caption,
                    keyboard.createInlineKeyboard()
            );

            return;
        }

        try {
            String photoUrl = storage.getPhotoUrl(photoKey);

            print.outputPhotoWithKeyboard(
                    userId,
                    photoUrl,
                    caption,
                    keyboard.createInlineKeyboard()
            );

        } catch (Exception e) {

            log.error("Не удалось отправить фото анкеты {}", id, e);

            print.outputWithKeyboard(
                    userId,
                    caption + "\n\n⚠️ Фото временно недоступно.",
                    keyboard.createInlineKeyboard()
            );
        }
    }


    private void finish(String userId, ViewSession session,
                        ConsoleWriter print) throws Exception {

        String[] likedIds = session.getLikes();
        log.info("Пользователь {} завершил просмотр анкет. Лайков: {}",
                userId, likedIds.length);
        results.put(userId, likedIds);
        sessions.remove(userId);

        print.output(userId,
                "Просмотр завершён!\n");

        likeManager.sendLikes(userId, likedIds, print);
        likeManager.finishViewing(userId, print);
    }

    public String[] getResults(String userId) {
        return results.get(userId);
    }

    private void quickSort(String[] ids, int[] scores,
                           int low, int high) {

        int i = low;
        int j = high;

        int pivot = scores[low + (high - low) / 2];

        while (i <= j) {

            while (scores[i] > pivot) {
                i++;
            }

            while (scores[j] < pivot) {
                j--;
            }

            if (i <= j) {

                int tempScore = scores[i];
                scores[i] = scores[j];
                scores[j] = tempScore;

                String tempId = ids[i];
                ids[i] = ids[j];
                ids[j] = tempId;

                i++;
                j--;
            }
        }

        if (low < j) {
            quickSort(ids, scores, low, j);
        }

        if (i < high) {
            quickSort(ids, scores, i, high);
        }
    }
}
