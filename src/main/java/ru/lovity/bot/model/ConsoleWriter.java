package ru.lovity.bot.model;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;

public interface ConsoleWriter {

    void output(String userId, String text)
            throws Exception;

    void outputWithKeyboard(
            String userId,
            String text,
            ReplyKeyboard keyboard
    ) throws Exception;

    void outputPhotoWithKeyboard(
            String userId,
            String photoUrl,
            String caption,
            ReplyKeyboard keyboard
    ) throws Exception;
}
