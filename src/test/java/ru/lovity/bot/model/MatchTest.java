package ru.lovity.bot.model;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

public class MatchTest {

    @Test
    void testFullMatch() {
        Match match = new Match();

        JsonObject first = new JsonObject();
        first.addProperty("1", "Да");
        first.addProperty("2", "Нет");

        JsonObject second = new JsonObject();
        second.addProperty("1", "Да");
        second.addProperty("2", "Нет");

        int result = match.ifMatch(first, second);

        Assertions.assertEquals(100, result);
    }

    @Test
    void testHalfMatch() {
        Match match = new Match();

        JsonObject first = new JsonObject();
        first.addProperty("1", "Да");
        first.addProperty("2", "Нет");

        JsonObject second = new JsonObject();
        second.addProperty("1", "Да");
        second.addProperty("2", "Да");

        int result = match.ifMatch(first, second);

        Assertions.assertEquals(50, result);
    }

    @Test
    void testNoMatch() {
        Match match = new Match();

        JsonObject first = new JsonObject();
        first.addProperty("1", "Нет");
        first.addProperty("2", "Нет");

        JsonObject second = new JsonObject();
        second.addProperty("1", "Да");
        second.addProperty("2", "Да");

        int result = match.ifMatch(first, second);

        Assertions.assertEquals(1, result);
    }

    @Test
    void testMissingAnswer() {
        Match match = new Match();

        JsonObject first = new JsonObject();
        first.addProperty("1", "Да");
        first.addProperty("2", "Нет");

        JsonObject second = new JsonObject();
        second.addProperty("1", "Да");

        int result = match.ifMatch(first, second);

        Assertions.assertEquals(50, result);
    }

    @Test
    void testNoQuestions() {
        Match match = new Match();

        JsonObject first = new JsonObject();
        first.addProperty("gender", "М");

        JsonObject second = new JsonObject();
        second.addProperty("gender", "Ж");

        int result = match.ifMatch(first, second);

        Assertions.assertEquals(1, result);
    }

    @Test
    void testSameGender() {
        Match match = new Match();

        JsonObject first = new JsonObject();
        first.addProperty("gender", "М");
        first.addProperty("1", "Нет");

        JsonObject second = new JsonObject();
        second.addProperty("gender", "М");
        second.addProperty("1", "Да");

        int result = match.ifMatch(first, second);

        Assertions.assertEquals(-1, result);
    }

    @Test
    void testIgnoreCase() {
        Match match = new Match();

        JsonObject first = new JsonObject();
        first.addProperty("gender", "М");
        first.addProperty("1", "нет");
        first.addProperty("2", "ДА");

        JsonObject second = new JsonObject();
        second.addProperty("gender", "Ж");
        second.addProperty("1", "НЕТ");
        second.addProperty("2", "да");

        int result = match.ifMatch(first, second);

        Assertions.assertEquals(100, result);
    }

    @Test
    void testIgnoreSpaces() {
        Match match = new Match();

        JsonObject first = new JsonObject();
        first.addProperty("gender", "М");
        first.addProperty("1", " Нет ");
        first.addProperty("2", "Да");

        JsonObject second = new JsonObject();
        second.addProperty("gender", "Ж");
        second.addProperty("1", "Нет");
        second.addProperty("2", " Да ");

        int result = match.ifMatch(first, second);

        Assertions.assertEquals(100, result);
    }
}
