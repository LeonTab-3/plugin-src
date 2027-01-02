package com.leontab.paintingswitch;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaintingSwitchPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        PaintingSwitchPlugin plugin = MockBukkit.load(PaintingSwitchPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "paintingswitch.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everyPictureGetsItsTurn() {
        List<String> all = List.of("a", "b", "c", "d");
        assertEquals(List.of("c", "d", "a"), PaintingSwitchPlugin.others(all, "b", false));
        assertEquals(List.of("a", "d", "c"), PaintingSwitchPlugin.others(all, "b", true));
    }

    @Test
    void onePictureHasNoOthers() {
        assertEquals(List.of(), PaintingSwitchPlugin.others(List.of("a"), "a", false));
    }
}
