package com.leontab.rockpaperscissors;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RockPaperScissorsPluginTest {

    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        MockBukkit.load(RockPaperScissorsPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theRulesAreRight() {
        assertTrue(Choice.PAPER.beats(Choice.ROCK));
        assertTrue(Choice.SCISSORS.beats(Choice.PAPER));
        assertTrue(Choice.ROCK.beats(Choice.SCISSORS));
        assertFalse(Choice.ROCK.beats(Choice.PAPER));
        assertFalse(Choice.ROCK.beats(Choice.ROCK));
    }

    @Test
    void theChoiceIsSecretUntilBothChose() {
        alice.performCommand("rps Bob rock");
        alice.nextMessage();
        assertFalse(bob.nextMessage().contains("chose rock"));
        bob.performCommand("rps Alice paper");
        assertEquals("§6You: paper, Alice: rock. §aYou won!", bob.nextMessage());
        assertEquals("§6You: rock, Bob: paper. §cYou lost.", alice.nextMessage());
    }

    @Test
    void aFinishedGameIsNotPlayedAgain() {
        alice.performCommand("rps Bob rock");
        bob.performCommand("rps Alice rock");
        alice.nextMessage();
        assertEquals("§6You: rock, Bob: rock. §eNobody won.", alice.nextMessage());
        alice.performCommand("rps Bob paper");
        assertEquals("§aYou chose paper. Now Bob has to choose.", alice.nextMessage());
    }
}
