package com.leontab.rocketlauncher;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RocketLauncherPluginTest {

    private ServerMock server;
    private RocketLauncherPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RocketLauncherPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "rocketlauncher.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private double healthAt(double distance) {
        PlayerMock victim = server.addPlayer();
        victim.setLocation(player.getLocation().add(100 + distance, 0, 0));
        plugin.explode(player.getLocation().add(100, 0, 0), player);
        victim.setLocation(player.getLocation().add(-100, 0, 0));
        return victim.getHealth();
    }

    @Test
    void nearVictimsAreHurtMore() {
        assertEquals(12, healthAt(0));
        assertEquals(16, healthAt(1.5), 0.01);
        assertEquals(20, healthAt(4));
    }

    @Test
    void rocketsAreNeeded() {
        player.setGameMode(GameMode.SURVIVAL);
        player.performCommand("rocketlauncher");
        player.nextMessage();
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
        assertEquals("§cYou need a firework rocket.", player.nextMessage());
    }
}
