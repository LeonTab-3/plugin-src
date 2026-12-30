package com.leontab.dragoneggs;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DragonEggsPluginTest {

    private ServerMock server;
    private DragonEggsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DragonEggsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void everybodyGetsAReward() {
        PlayerMock friend = server.addPlayer("Friend");
        Map<UUID, Double> hits = new LinkedHashMap<>();
        hits.put(friend.getUniqueId(), 50.0);
        hits.put(player.getUniqueId(), 150.0);
        hits.put(UUID.randomUUID(), 0.0);
        plugin.share(hits);
        assertEquals("§dThe dragon is dead! Player 75%, Friend 25%", player.nextMessage());
        assertEquals(5, Diamonds.count(friend));
        assertEquals(10, player.getLevel());
    }

    @Test
    void thereIsOnlyOneEgg() {
        plugin.putEgg(player.getWorld());
        Block egg = player.getWorld().getHighestBlockAt(0, 0);
        assertEquals(Material.DRAGON_EGG, egg.getType());
        plugin.putEgg(player.getWorld());
        assertEquals(Material.AIR, egg.getRelative(BlockFace.UP).getType());
    }
}
