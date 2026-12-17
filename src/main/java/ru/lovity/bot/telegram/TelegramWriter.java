package ru.lovity.bot.telegram;

import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import ru.lovity.bot.model.ConsoleWriter;

public class TelegramWriter implements ConsoleWriter {

    private final TelegramClient api;

    public TelegramWriter(TelegramClient api) {
        this.api = api;
    }

    @Override
    public void output(String userId, String text)
            throws Exception {

        String chatId = userId.replaceFirst(
                "^telegram:", ""
        );

        SendMessage message = new SendMessage(chatId, text);

        api.execute(message);
    }

    @Override
    public void outputWithKeyboard(
            String userId,
            String text,
            ReplyKeyboard keyboard
    ) throws Exception {

        String chatId = userId.replaceFirst(
                "^telegram:", ""
        );

        SendMessage message = new SendMessage(chatId, text);
        message.setReplyMarkup(keyboard);

        api.execute(message);
    }

    @Override
    public void outputPhotoWithKeyboard(
            String userId,
            String photoUrl,
            String caption,
            ReplyKeyboard keyboard
    ) throws Exception {

        String chatId = userId.replaceFirst(
                "^telegram:", ""
        );

        SendPhoto photo = new SendPhoto(
                chatId,
                new InputFile(photoUrl)
        );

        photo.setCaption(caption);
        photo.setReplyMarkup(keyboard);

        api.execute(photo);
    }
}
