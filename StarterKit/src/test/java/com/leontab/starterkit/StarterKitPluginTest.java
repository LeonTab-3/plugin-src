package com.leontab.starterkit;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StarterKitPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        StarterKitPlugin plugin = MockBukkit.load(StarterKitPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "starterkit.manage", true);
        player.getInventory().clear();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theTeamChoosesTheItems() {
        player.performCommand("starterkit save");
        assertEquals("§cYour inventory is empty.", player.nextMessage());
        player.getInventory().setItem(3, new ItemStack(Material.CAKE));
        player.getInventory().setItem(7, new ItemStack(Material.APPLE, 9));
        player.performCommand("starterkit save");
        assertEquals("§aNew players get these 2 stacks from now on.", player.nextMessage());
        player.getInventory().clear();
        player.performCommand("starterkit test");
        assertTrue(player.getInventory().contains(Material.CAKE));
        assertTrue(player.getInventory().contains(Material.APPLE, 9));
    }

    @Test
    void newPlayersGetTheFirstKit() {
        PlayerMock newbie = new PlayerMock(server, "Newbie") {
            @Override
            public boolean hasPlayedBefore() {
                return false;
            }
        };
        server.getPluginManager().callEvent(new PlayerJoinEvent(newbie, ""));
        assertTrue(newbie.getInventory().contains(Material.BREAD, 16));
    }
}
