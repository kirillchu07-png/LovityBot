package ru.lovity.bot.model;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class UserSessionTest {

    @Test
    void testInitialQuestionIndex() {
        UserSession session = new UserSession();

        int result = session.getQuestionIndex();

        Assertions.assertEquals(0, result);
    }

    @Test
    void testNextQuestion() {
        UserSession session = new UserSession();

        session.nextQuestion();

        int result = session.getQuestionIndex();

        Assertions.assertEquals(1, result);
    }

    @Test
    void testNextQuestionNumber() {
        UserSession session = new UserSession();

        int first = session.nextQuestionNumber();
        int second = session.nextQuestionNumber();
        int third = session.nextQuestionNumber();

        Assertions.assertEquals(1, first);
        Assertions.assertEquals(2, second);
        Assertions.assertEquals(3, third);
    }
}