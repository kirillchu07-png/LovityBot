import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import ru.lovity.bot.commands.Command;
import ru.lovity.bot.commands.StartCommand;
import ru.lovity.bot.commands.HelpCommand;
import ru.lovity.bot.commands.ViewCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.lovity.bot.core.CommandDispatcher;

import ru.lovity.bot.model.ConsoleReader;
import ru.lovity.bot.model.ConsoleWriter;
import ru.lovity.bot.model.IncomingMessage;

import ru.lovity.bot.telegram.TelegramReader;
import ru.lovity.bot.telegram.TelegramWriter;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

class Main {
    private static final Logger log =
            LoggerFactory.getLogger(Main.class);
    public static void main(String[] args)
            throws Exception {

        String token = System.getenv("BOT_TOKEN");

        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Не указан BOT_TOKEN"
            );
        }

        TelegramClient api =
                new OkHttpTelegramClient(token);

        ConsoleReader console =
                new TelegramReader();

        ConsoleWriter print =
                new TelegramWriter(api);

        StartCommand startCommand =
                new StartCommand(api);

        ViewCommand viewCommand =
                new ViewCommand();

        HelpCommand helpCommand =
                new HelpCommand();

        List<Command> commands = List.of(
                startCommand,
                helpCommand,
                viewCommand
        );

        CommandDispatcher dispatcher =
                new CommandDispatcher(
                        commands,
                        print
                );

        TelegramReader reader =
                (TelegramReader) console;

        TelegramBotsLongPollingApplication application =
                new TelegramBotsLongPollingApplication();

        application.registerBot(
                token,
                reader
        );

        List<BotCommand> menuCommands = List.of(
                new BotCommand("start", "🧩 Заполнение твоего профиля"),
                new BotCommand("view", "👥 Начать просмотр анкет"),
                new BotCommand("help", "❓ Список доступных команд")
        );

        api.execute(new SetMyCommands(menuCommands));

        log.info("Telegram-бот запущен!");;

        while (true) {

            try {

                IncomingMessage message =
                        console.readLine();

                dispatcher.dispatch(message);

            } catch (Exception e) {

                log.error("Ошибка при обработке сообщения", e);
            }
        }
    }
}
