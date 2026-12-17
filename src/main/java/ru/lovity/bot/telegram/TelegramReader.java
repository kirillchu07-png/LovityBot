package ru.lovity.bot.telegram;

import ru.lovity.bot.model.ConsoleReader;
import ru.lovity.bot.model.IncomingMessage;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class TelegramReader implements ConsoleReader, LongPollingSingleThreadUpdateConsumer {

    private final BlockingQueue<IncomingMessage> messages = new LinkedBlockingQueue<>();

    @Override
    public void consume(Update update) {

        // Обработка нажатий inline-кнопок
        if (update.hasCallbackQuery()) {
            var callback = update.getCallbackQuery();

            String data = callback.getData();
            Long chatId = callback.getMessage().getChatId();
            String userId = "telegram:" + chatId;

            messages.add(new IncomingMessage(userId, data));
            return;
        }

        // Проверяем наличие обычного сообщения
        if (!update.hasMessage()) return;

        var message = update.getMessage();

        // Работаем только с личными сообщениями
        if (!message.getChat().isUserChat()) return;

        String userId = "telegram:" + message.getChatId();

        // Обработка фотографии
        if (message.hasPhoto()) {
            var photos = message.getPhoto();

            // Берём фотографию наибольшего размера
            var photo = photos.get(photos.size() - 1);

            String photoFileId = photo.getFileId();

            messages.add(new IncomingMessage(userId, null, photoFileId));
            return;
        }

        // Обработка текста
        if (!message.hasText()) return;

        String text = message.getText();

        messages.add(new IncomingMessage(userId, text));
    }

    @Override
    public IncomingMessage readLine() throws InterruptedException {
        return messages.take();
    }
}
