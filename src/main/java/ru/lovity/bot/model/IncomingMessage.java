package ru.lovity.bot.model;

public record IncomingMessage(
        String userId,
        String text,
        String photoFileId
) {
    public IncomingMessage(String userId, String text) {
        this(userId, text, null);
    }
}
