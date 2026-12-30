package com.leontab.todolist;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TodoListPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(TodoListPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        friend.setOp(false);
        player.performCommand("todo add Build a bridge");
        player.performCommand("todo add Light up the cave");
        player.nextMessage();
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyOnePlayerTakesIt() {
        player.performCommand("todo take 1");
        assertEquals("§aThis is yours now: Build a bridge", player.nextMessage());
        friend.performCommand("todo take 1");
        assertEquals("§cPlayer already does this.", friend.nextMessage());
        player.performCommand("todo done 1");
        assertEquals("§aPlayer finished: Build a bridge", friend.nextMessage());
        friend.performCommand("todo");
        assertEquals("§6To do:", friend.nextMessage());
        assertEquals("§e1. §fLight up the cave", friend.nextMessage());
    }

    @Test
    void othersCannotRemoveIt() {
        friend.performCommand("todo remove 2");
        assertEquals("§cOnly the author can remove this.", friend.nextMessage());
        player.performCommand("todo remove 2");
        assertEquals("§eRemoved: Light up the cave", player.nextMessage());
        player.performCommand("todo remove 2");
        assertEquals("§cThere is no number 2 on the list.", player.nextMessage());
    }
}
