package com.leontab.playerheads;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerHeadsPluginTest {

    private PlayerHeadsPlugin plugin;
    private PlayerMock victim;
    private PlayerMock killer;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        plugin = MockBukkit.load(PlayerHeadsPlugin.class);
        victim = server.addPlayer("Victim");
        killer = server.addPlayer("Killer");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private long droppedHeads() {
        return victim.getWorld().getEntitiesByClass(Item.class).stream()
                .filter(item -> item.getItemStack().getType() == Material.PLAYER_HEAD).count();
    }

    @Test
    void killDropsTheHead() {
        plugin.getConfig().set("chance", 100);
        victim.setKiller(killer);
        victim.setHealth(0);
        assertEquals(1, droppedHeads());
    }

    @Test
    void noHeadWithoutAKiller() {
        plugin.getConfig().set("chance", 100);
        victim.setHealth(0);
        assertEquals(0, droppedHeads());
    }

    @Test
    void chanceZeroNeverDrops() {
        plugin.getConfig().set("chance", 0);
        victim.setKiller(killer);
        victim.setHealth(0);
        assertEquals(0, droppedHeads());
    }

    @Test
    void headShowsBothNames() {
        String text = plugin.createHead(victim, killer).getItemMeta().getDisplayName()
                + plugin.createHead(victim, killer).getItemMeta().getLore();
        assertTrue(text.contains("Victim"));
        assertTrue(text.contains("Killer"));
    }
}
