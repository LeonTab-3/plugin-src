package com.leontab.throwtnt;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.TNTPrimedMock;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Throwing is tested by the player in .github/scripts/play.js, because MockBukkit cannot spawn TNT. */
class ThrowTntPluginTest {

    private ServerMock server;
    private ThrowTntPlugin plugin;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ThrowTntPlugin.class);
        block = server.addSimpleWorld("world").getBlockAt(1, 60, 1);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int destroyedBlocks(boolean thrown) {
        TNTPrimed tnt = new TNTPrimedMock(server, UUID.randomUUID()) {
        };
        if (thrown) {
            tnt.getPersistentDataContainer().set(new NamespacedKey(plugin, "thrown"), PersistentDataType.BYTE,
                    (byte) 1);
        }
        EntityExplodeEvent event = new EntityExplodeEvent(tnt, block.getLocation(), new ArrayList<>(List.of(block)),
                1);
        server.getPluginManager().callEvent(event);
        return event.blockList().size();
    }

    @Test
    void thrownTntKeepsBlocks() {
        assertEquals(0, destroyedBlocks(true));
    }

    @Test
    void normalTntStillDestroysBlocks() {
        assertEquals(1, destroyedBlocks(false));
    }
}
