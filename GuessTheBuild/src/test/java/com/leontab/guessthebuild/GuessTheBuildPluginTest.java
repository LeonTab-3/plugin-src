package com.leontab.guessthebuild;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GuessTheBuildPluginTest {

    private ServerMock server;
    private GuessTheBuildPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GuessTheBuildPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "guessthebuild.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("guessthebuild");
        friend.performCommand("guessthebuild");
        player.performCommand("guessthebuild start");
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

    private PlayerMock guesser() {
        return player.equals(game.builder()) ? friend : player;
    }

    @Test
    void everybodyBuildsOnce() {
        server.getScheduler().performTicks(20);
        Player first = game.builder();
        assertNotNull(first);
        PlayerMock guesser = guesser();
        heard(guesser);
        game.guess(guesser);
        assertTrue(heard(guesser).contains("§a" + guesser.getName() + " knows it!"));
        assertEquals(3, game.points.get(guesser));
        assertEquals(1, game.points.get(first));
        server.getScheduler().performTicks(20);
        assertEquals(guesser, game.builder());
        game.guess(guesser());
        server.getScheduler().performTicks(20);
        assertFalse(game.isRunning());
        assertTrue(heard(guesser).stream().anyMatch(text -> text.endsWith("won Guess the Build!")));
    }

    @Test
    void onlyTheBuilderBuilds() {
        server.getScheduler().performTicks(20);
        Block place = game.sky().add(5, 1, 6).getBlock();
        PlayerMock guesser = guesser();
        assertTrue(game.allowsBlock(game.builder(), place));
        assertFalse(game.allowsBlock(guesser, place));
        assertFalse(game.allowsBlock(game.builder(), place.getRelative(-5, 0, 0)));
        assertTrue(guesser.getInventory().isEmpty());
        assertFalse(game.builder().getInventory().isEmpty());
    }

    @Test
    void theTimeRunsOut() {
        server.getScheduler().performTicks(20);
        PlayerMock guesser = guesser();
        heard(guesser);
        String word = game.word();
        server.getScheduler().performTicks(20 * 45);
        assertTrue(heard(guesser).stream().anyMatch(text -> text.startsWith("§eIt begins with ")));
        server.getScheduler().performTicks(20 * 45);
        assertTrue(heard(guesser).contains("§bThe word was " + word + "."));
        assertEquals(guesser, game.builder());
    }
}
