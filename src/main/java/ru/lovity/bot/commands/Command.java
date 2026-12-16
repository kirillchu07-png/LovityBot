package ru.lovity.bot.commands;
import ru.lovity.bot.model.Writer;

public interface Command {
    String getName();

    void execute(String userId, Writer print)
            throws Exception;
    default boolean hasSession(String userId){
        return false;
    }
    default void handleAnswer(String userId, String text, Writer print)throws Exception{
    }
    default boolean hasIncomingSession(String userId) {
        return false;
    }

}
