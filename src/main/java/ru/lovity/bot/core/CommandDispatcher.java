package ru.lovity.bot.core;

import ru.lovity.bot.commands.Command;
import ru.lovity.bot.model.ConsoleWriter;
import ru.lovity.bot.model.IncomingMessage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CommandDispatcher {

    private static final Logger log =
            LoggerFactory.getLogger(CommandDispatcher.class);

    private final Map<String, Command> commands =
            new HashMap<>();

    private final Map<String, Command> activeCommands =
            new HashMap<>();

    private final ConsoleWriter print;

    public CommandDispatcher(
            List<Command> commandList,
            ConsoleWriter print
    ) {

        this.print = print;

        for (Command command : commandList) {
            commands.put(command.getName(), command);
        }
    }

    public void dispatch(IncomingMessage message)
            throws Exception {

        String userId = message.userId();

        // Фотография обрабатывается отдельно от текста
        if (message.photoFileId() != null) {

            Command command = activeCommands.get(userId);

            if (command != null) {
                command.handlePhoto(
                        userId,
                        message.photoFileId(),
                        print
                );

                if (!command.hasSession(userId)) {
                    activeCommands.remove(userId);
                }

            } else {
                print.output(
                        userId,
                        "Сначала начни заполнение анкеты через /start"
                );
            }

            return;
        }

        String text = message.text();

        if (text == null) {
            return;
        }

        // Обработка активной входящей сессии
        for (Command command : commands.values()) {

            if (command.hasIncomingSession(userId)) {
                command.handleAnswer(userId, text, print);
                return;
            }
        }

        // Обработка команд
        if (commands.containsKey(text)) {

            Command command = commands.get(text);

            log.info(
                    "Пользователь {} вызвал команду {}",
                    userId,
                    text
            );

            activeCommands.remove(userId);

            command.execute(userId, print);

            if (command.hasSession(userId)) {
                activeCommands.put(userId, command);
            }

        } else if (text.startsWith("/")) {

            log.warn(
                    "Получена неизвестная команда: {}",
                    text
            );

            print.output(userId, "Команда не найдена");

        } else if (activeCommands.containsKey(userId)) {

            Command command = activeCommands.get(userId);

            command.handleAnswer(userId, text, print);

            if (!command.hasSession(userId)) {
                activeCommands.remove(userId);
            }

        } else {

            print.output(userId, "Ниче не понял");
        }
    }
}
