package ru.lovity.bot.model;

import ru.lovity.bot.service.ProfileFinder;
import ru.lovity.bot.telegram.Keyboard;
import ru.lovity.bot.storage.S3StorageService;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class LikeManager {

    private final Map<String, Queue<String>> requests =
            new HashMap<>();

    private final Map<String, String> activeRequests =
            new HashMap<>();

    private final Set<String> viewingUsers =
            new HashSet<>();

    private final ProfileFinder profileFinder;

    private final Keyboard keyboard = new Keyboard();

    private S3StorageService storage;

    public LikeManager(ProfileFinder profileFinder) {
        this.profileFinder = profileFinder;
    }

    public boolean hasSession(String userId) {
        return activeRequests.containsKey(userId);
    }

    public void startViewing(String userId) {
        viewingUsers.add(userId);
    }

    public void finishViewing(
            String userId,
            ConsoleWriter print
    ) throws Exception {

        viewingUsers.remove(userId);

        if (!activeRequests.containsKey(userId)) {
            showNextRequest(userId, print);
        }
    }

    public void sendLikes(
            String senderId,
            String[] likedIds,
            ConsoleWriter print
    ) throws Exception {

        for (String likedId : likedIds) {

            if (likedId == null || likedId.equals(senderId)) {
                continue;
            }

            Queue<String> queue = requests.computeIfAbsent(
                    likedId,
                    key -> new ArrayDeque<>()
            );

            if (!queue.contains(senderId)
                    && !senderId.equals(activeRequests.get(likedId))) {

                queue.add(senderId);
            }

            if (!activeRequests.containsKey(likedId)
                    && !viewingUsers.contains(likedId)) {

                showNextRequest(likedId, print);
            }
        }
    }

    private void showNextRequest(
            String userId,
            ConsoleWriter print
    ) throws Exception {

        if (viewingUsers.contains(userId)) {
            return;
        }

        Queue<String> queue = requests.get(userId);

        if (queue == null || queue.isEmpty()) {
            activeRequests.remove(userId);
            requests.remove(userId);
            return;
        }

        String senderId = queue.poll();

        activeRequests.put(userId, senderId);

        String profile = profileFinder.profilForUser(senderId);

        String caption =
                "Тебе поставили лайк!\n\n"
                        + "Анкета пользователя:\n"
                        + profile
                        + "\n\nНравится ли он тебе?";

        String photoKey = profileFinder.getPhotoKey(senderId);

        if (photoKey == null || photoKey.isBlank()) {

            print.outputWithKeyboard(
                    userId,
                    caption,
                    keyboard.createLikeKeyboard()
            );

            return;
        }

        try {

            if (storage == null) {
                storage = new S3StorageService();
            }

            String photoUrl = storage.getPhotoUrl(photoKey);

            print.outputPhotoWithKeyboard(
                    userId,
                    photoUrl,
                    caption,
                    keyboard.createLikeKeyboard()
            );
        } catch (Exception e) {

            print.outputWithKeyboard(
                    userId,
                    caption + "\n\n⚠️ Фото временно недоступно.",
                    keyboard.createLikeKeyboard()
            );
        }
    }

    public void handleAnswer(
            String userId,
            String answer,
            ConsoleWriter print
    ) throws Exception {

        String senderId = activeRequests.get(userId);

        if (senderId == null) {
            return;
        }

        answer = answer.trim().toLowerCase();

        if (!answer.equals("like") && !answer.equals("skip")) {
            print.output(userId, "Напиши like или skip.");
            return;
        }

        if (answer.equals("like")) {

            print.output(
                    userId,
                    "У вас взаимная симпатия!\n"
                            + "Telegram ID: " + senderId
            );

            print.output(
                    senderId,
                    "У вас взаимная симпатия!\n"
                            + "Telegram ID: " + userId
            );
        }

        activeRequests.remove(userId);

        showNextRequest(userId, print);
    }
}
