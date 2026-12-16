package ru.lovity.bot.model;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;

public interface Writer {
    void output(String userId, String text)
            throws Exception;

    void outputWithKeyboard(String userId, String text, ReplyKeyboard keyboard)
            throws Exception;
}