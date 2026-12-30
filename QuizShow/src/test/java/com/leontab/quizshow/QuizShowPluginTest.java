package com.leontab.quizshow;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class QuizShowPluginTest {

    private ServerMock server;
    private QuizShowPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(QuizShowPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "quizshow.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("quizshow");
        friend.performCommand("quizshow");
        player.performCommand("quizshow start");
        game = plugin.game;
        heard(player);
        heard(friend);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static List<String> heard(PlayerMock who) {
        List<String> texts = new ArrayList<>();
        for (String text = who.nextMessage(); text != null; text = who.nextMessage()) {
            texts.add(text);
        }
        return texts;
    }

    private void stand(PlayerMock who, int field) {
        who.setLocation(game.sky().add(field * 7 + 3.5, 1, 3.5));
    }

    @Test
    void wrongAnswersFall() {
        server.getScheduler().performTicks(60);
        int right = game.question().right();
        assertEquals(4, heard(player).size());
        stand(player, right);
        stand(friend, (right + 1) % 3);
        server.getScheduler().performTicks(20 * 10 + 30);
        assertTrue(heard(friend).contains("§6Player won Quiz Show!"));
    }

    @Test
    void whenNobodyKnowsItGoesOn() {
        server.getScheduler().performTicks(60);
        int right = game.question().right();
        stand(player, (right + 1) % 3);
        stand(friend, (right + 2) % 3);
        heard(friend);
        game.solve();
        assertTrue(heard(friend).contains("§eNobody knew it. The question does not count."));
        server.getScheduler().performTicks(40);
        assertTrue(game.isRunning());
    }

    @Test
    void questionsAreMixed() {
        Game.Question question = Game.parse("Who? | Me | You | They", new Random(5));
        assertEquals("Me", question.answers().get(question.right()));
        assertNull(Game.parse("Who? | Me", new Random()));
    }
}
