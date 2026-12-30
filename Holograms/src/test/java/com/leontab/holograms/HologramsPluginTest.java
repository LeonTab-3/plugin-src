package com.leontab.holograms;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HologramsPluginTest {

    private ServerMock server;
    private HologramsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HologramsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "holograms.use", true);
        player.getWorld().loadChunk(player.getLocation().getBlockX() >> 4, player.getLocation().getBlockZ() >> 4);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private List<String> texts() {
        return player.getWorld().getEntitiesByClass(ArmorStand.class).stream().filter(stand -> !stand.isDead())
                .sorted(Comparator.comparingDouble((ArmorStand stand) -> -stand.getLocation().getY()))
                .map(Entity::getCustomName).toList();
    }

    @Test
    void linesStandBelowEachOther() {
        player.performCommand("hologram create shop &6Welcome!");
        player.performCommand("hologram line shop Everything is cheap");
        assertEquals(List.of("§6Welcome!", "Everything is cheap"), texts());
        player.performCommand("hologram delete shop");
        assertEquals(List.of(), texts());
    }

    @Test
    void namesAreUnique() {
        player.performCommand("hologram create shop Hi");
        player.nextMessage();
        player.performCommand("hologram create Shop Hi");
        assertEquals("§cThis name is taken.", player.nextMessage());
        player.performCommand("hologram move other");
        assertEquals("§cThere is no text with this name.", player.nextMessage());
        server.getPluginManager().disablePlugin(plugin);
        assertEquals(List.of(), texts());
    }
}
