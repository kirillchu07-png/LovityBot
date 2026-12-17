package ru.lovity.bot.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

class LikeManagerTest {

    @Test
    void testIgnoreSelfLike() throws Exception {
        LikeManager manager = new LikeManager(null);

        String[] likedIds = {"1"};

        manager.sendLikes("1", likedIds, null);

        Assertions.assertFalse(manager.hasSession("1"));
    }

    @Test
    void testEmptyLikes() throws Exception {
        LikeManager manager = new LikeManager(null);

        String[] likedIds = {};

        manager.sendLikes("1", likedIds, null);

        Assertions.assertFalse(manager.hasSession("1"));
    }

    @Test
    void testAnswerWithoutSession() throws Exception {
        LikeManager manager = new LikeManager(null);

        manager.handleAnswer("1", "like", null);

        Assertions.assertFalse(manager.hasSession("1"));
    }

    @Test
    void testFinishViewingWithoutLikes() throws Exception {
        LikeManager manager = new LikeManager(null);

        manager.startViewing("1");
        manager.finishViewing("1", null);

        Assertions.assertFalse(manager.hasSession("1"));
    }

    @Test
    void testLikeWhileViewing() throws Exception {
        LikeManager manager = new LikeManager(null);

        manager.startViewing("2");

        String[] likedIds = {"2"};

        manager.sendLikes("1", likedIds, null);

        Assertions.assertFalse(manager.hasSession("2"));
    }
}