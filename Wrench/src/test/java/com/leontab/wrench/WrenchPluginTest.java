package com.leontab.wrench;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Slab;
import org.bukkit.block.data.type.Stairs;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WrenchPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        WrenchPlugin plugin = MockBukkit.load(WrenchPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "wrench.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theNextValueComesAfterTheLast() {
        assertEquals("b", WrenchPlugin.next(List.of("a", "b", "c"), "a"));
        assertEquals("a", WrenchPlugin.next(List.of("a", "b", "c"), "c"));
    }

    @Test
    void slabsAndStairsTurnUpsideDown() {
        Slab slab = (Slab) WrenchPlugin.turn(Material.OAK_SLAB.createBlockData(), true);
        assertEquals(Slab.Type.TOP, slab.getType());
        Stairs stairs = (Stairs) WrenchPlugin.turn(Material.OAK_STAIRS.createBlockData(), true);
        assertEquals(Bisected.Half.TOP, stairs.getHalf());
        assertNull(WrenchPlugin.turn(Material.STONE.createBlockData(), false));
    }
}
