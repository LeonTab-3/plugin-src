package com.leontab.votetime;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VoteTimePluginTest {

    private VoteTimePlugin plugin;
    private World world;
    private final List<PlayerMock> players = new ArrayList<>();

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(VoteTimePlugin.class);
        world = server.addSimpleWorld("world");
        for (int i = 0; i < 4; i++) {
            PlayerMock player = server.addPlayer();
            player.setLocation(world.getSpawnLocation());
            players.add(player);
        }
        world.setFullTime(24_000 + 18_000);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void halfOfThePlayersIsEnough() {
        players.get(0).performCommand("voteday");
        players.get(0).performCommand("voteday"); // Counts once
        assertEquals(42_000, world.getFullTime());
        players.get(1).performCommand("voteday");
        assertEquals(48_000, world.getFullTime());
    }

    @Test
    void oldVotesDoNotCount() {
        players.get(0).performCommand("voteday");
        plugin.clock = Clock.offset(Clock.systemUTC(), Duration.ofSeconds(61));
        players.get(1).performCommand("voteday");
        assertEquals(42_000, world.getFullTime());
    }

    @Test
    void weatherHasItsOwnVote() {
        world.setStorm(true);
        players.get(0).performCommand("voteday");
        players.get(1).performCommand("votesun");
        assertTrue(world.hasStorm());
        players.get(2).performCommand("votesun");
        assertFalse(world.hasStorm());
        assertEquals(42_000, world.getFullTime());
    }

    @Test
    void dayStaysDay() {
        world.setFullTime(6000);
        players.forEach(player -> player.performCommand("voteday"));
        assertEquals(6000, world.getFullTime());
    }
}
