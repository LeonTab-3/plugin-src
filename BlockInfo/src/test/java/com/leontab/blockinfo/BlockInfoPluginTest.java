package com.leontab.blockinfo;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlockInfoPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(BlockInfoPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void namesAreNice() {
        assertEquals("Oak log", BlockInfoPlugin.nice("OAK_LOG"));
        assertEquals("Stone", BlockInfoPlugin.describe(Material.STONE.createBlockData()));
    }

    @Test
    void everyPlayerDecides() {
        player.performCommand("blockinfo");
        assertEquals("§aThe block info is on.", player.nextMessage());
    }
}
