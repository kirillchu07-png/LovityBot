package ru.lovity.bot.telegram;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.List;

public class Keyboard {

    public InlineKeyboardMarkup createInlineKeyboard() {
        InlineKeyboardButton likeButton = new InlineKeyboardButton("🩷");
        likeButton.setCallbackData("like");

        InlineKeyboardButton skipButton = new InlineKeyboardButton("👎");
        skipButton.setCallbackData("skip");

        InlineKeyboardButton stopButton = new InlineKeyboardButton("🛑 Стоп");
        stopButton.setCallbackData("stop");

        InlineKeyboardRow actionRow = new InlineKeyboardRow(skipButton, likeButton);
        InlineKeyboardRow controlRow = new InlineKeyboardRow(stopButton);

        return new InlineKeyboardMarkup(List.of(actionRow ,controlRow));
    }
    public InlineKeyboardMarkup createLikeKeyboard() {
        InlineKeyboardButton likeButton =
                new InlineKeyboardButton("🩷");

        likeButton.setCallbackData("like");

        InlineKeyboardButton skipButton =
                new InlineKeyboardButton("👎");

        skipButton.setCallbackData("skip");

        InlineKeyboardRow actionRow =
                new InlineKeyboardRow(skipButton, likeButton);

        return new InlineKeyboardMarkup(List.of(actionRow));
    }
    public ReplyKeyboardMarkup createKeyboard(String[] options) {
        List<KeyboardRow> rows = new ArrayList<>();
        KeyboardRow currentRow = new KeyboardRow();

        for (String option : options) {
            currentRow.add(option);

            if(currentRow.size() == 2) {
                rows.add(currentRow);
                currentRow = new KeyboardRow();
            }
        }

        if (!currentRow.isEmpty()) {
            rows.add(currentRow);
        }

        ReplyKeyboardMarkup keyboard = new ReplyKeyboardMarkup(rows);
        keyboard.setResizeKeyboard(true);
        keyboard.setOneTimeKeyboard(true);

        return keyboard;
    }
}
