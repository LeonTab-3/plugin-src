package com.leontab.lavasponge;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SpongeAbsorbEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LavaSpongePluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(LavaSpongePlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private Block at(int x) {
        return player.getWorld().getBlockAt(x, 60, 5);
    }

    private void placeSponge() {
        player.setGameMode(GameMode.SURVIVAL);
        player.simulateBlockPlace(Material.SPONGE, at(1).getLocation());
        server.getScheduler().performTicks(2);
    }

    @Test
    void soaksUpLavaNearby() {
        for (int x = 2; x <= 9; x++) {
            at(x).setType(Material.LAVA);
        }
        placeSponge();
        assertEquals(Material.WET_SPONGE, at(1).getType());
        assertEquals(Material.AIR, at(2).getType());
        assertEquals(Material.AIR, at(7).getType());
        assertEquals(Material.LAVA, at(8).getType());
    }

    @Test
    void staysDryWithoutLava() {
        at(3).setType(Material.LAVA);
        placeSponge();
        assertEquals(Material.SPONGE, at(1).getType());
        assertEquals(Material.LAVA, at(3).getType());
    }

    @Test
    void otherPluginsCanProtectTheLava() {
        server.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onAbsorb(SpongeAbsorbEvent event) {
                event.setCancelled(true);
            }
        }, server.getPluginManager().getPlugin("LavaSponge"));
        at(2).setType(Material.LAVA);
        placeSponge();
        assertEquals(Material.SPONGE, at(1).getType());
        assertEquals(Material.LAVA, at(2).getType());
    }
}
