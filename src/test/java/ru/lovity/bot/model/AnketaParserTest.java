package ru.lovity.bot.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import ru.lovity.bot.core.Paths;

import java.io.FileNotFoundException;

class AnketaParserTest {

    @Test
    void testReadLines() throws Exception {
        AnketaParser parser = new AnketaParser(Paths.PATH_RESOURCES + "anketa1.txt");

        Assertions.assertTrue(parser.hasNextLine());

        Assertions.assertEquals("Давай создадим тебе профиль!!!", parser.nextLine());

        Assertions.assertEquals("1. Как тебя зовут?", parser.nextLine());

        parser.close();
    }

    @Test
    void testEndOfFile() throws Exception {
        AnketaParser parser = new AnketaParser(Paths.PATH_RESOURCES + "anketa1.txt");

        for (int i = 0; i < 6; i++) {
            parser.nextLine();
        }

        Assertions.assertFalse(parser.hasNextLine());

        parser.close();
    }
}