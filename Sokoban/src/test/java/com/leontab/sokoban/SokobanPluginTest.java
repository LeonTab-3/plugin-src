package com.leontab.sokoban;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SokobanPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Room game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(SokobanPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("sokoban");
        game = (Room) player.getOpenInventory().getTopInventory().getHolder();
        for (int field = 0; field < game.walls.length; field++) {
            game.walls[field] = field % 9 == 0 || field % 9 == 8 || field < 9 || field >= 45;
        }
        game.goals.clear();
        game.boxes.clear();
        game.player = 10;
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aPushedBoxSolvesIt() {
        game.goals.add(13);
        game.boxes.add(12);
        game.click(player, 16, false);
        assertEquals(11, game.player);
        assertNull(player.nextMessage());
        game.click(player, 16, false);
        assertEquals(Set.of(13), game.boxes);
        assertEquals("§aSolved with 2 steps!", player.nextMessage());
    }

    @Test
    void twoBoxesAreTooHeavy() {
        game.goals.add(30);
        game.boxes.addAll(List.of(11, 12));
        game.click(player, 16, false);
        assertEquals(10, game.player);
        game.click(player, 1, false); // A wall
        assertEquals(10, game.player);
        game.click(player, 37, false);
        assertEquals(19, game.player);
    }

    @Test
    void aNewRoomIsNeverSolved() {
        player.performCommand("sokoban");
        Room room = (Room) player.getOpenInventory().getTopInventory().getHolder();
        assertFalse(room.isSolved());
        assertEquals(3, room.boxes.size());
        assertFalse(room.walls[room.player]);
    }
}
