package ru.lovity.bot.model;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import ru.lovity.bot.entity.Profile;


class ViewSessionTest {

    @Test
    void testGetIds() {
        String[] ids = {"1", "2", "3"};
        int[] scores = {100, 75, 50};

        ViewSession session = new ViewSession(ids, scores, 3);

        String[] result = session.getIds();

        Assertions.assertArrayEquals(ids, result);
    }

    @Test
    void testGetScores() {
        String[] ids = {"1", "2", "3"};
        int[] scores = {100, 75, 50};

        ViewSession session = new ViewSession(ids, scores, 3);

        int[] result = session.getScores();

        Assertions.assertArrayEquals(scores, result);
    }

    @Test
    void testGetCount() {
        String[] ids = {"1", "2", "3"};
        int[] scores = {100, 75, 50};

        ViewSession session = new ViewSession(ids, scores, 3);

        int result = session.getCount();

        Assertions.assertEquals(3, result);
    }

    @Test
    void testInitialIndex() {
        String[] ids = {"1", "2", "3"};
        int[] scores = {100, 75, 50};

        ViewSession session = new ViewSession(ids, scores, 3);

        int result = session.getIndex();

        Assertions.assertEquals(0, result);
    }

    @Test
    void testNextProfile() {
        String[] ids = {"1", "2", "3"};
        int[] scores = {100, 75, 50};

        ViewSession session = new ViewSession(ids, scores, 3);

        session.nextProfile();

        int result = session.getIndex();

        Assertions.assertEquals(1, result);
    }

    @Test
    void testInitialLikes() {
        String[] ids = {"1", "2", "3"};
        int[] scores = {100, 75, 50};

        ViewSession session = new ViewSession(ids, scores, 3);

        int result = session.getLikeCount();

        Assertions.assertEquals(0, result);
    }

    @Test
    void testAddLikes() {
        String[] ids = {"1", "2", "3"};
        int[] scores = {100, 75, 50};

        ViewSession session = new ViewSession(ids, scores, 3);

        session.addLike("1");
        session.addLike("3");

        String[] expected = {"1", "3"};
        String[] result = session.getLikes();

        Assertions.assertArrayEquals(expected, result);
        Assertions.assertEquals(2, session.getLikeCount());
    }
}