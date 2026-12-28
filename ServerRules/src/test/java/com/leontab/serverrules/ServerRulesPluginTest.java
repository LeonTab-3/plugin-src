package com.leontab.serverrules;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServerRulesPluginTest {

    private ServerMock server;
    private ServerRulesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ServerRulesPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private boolean canWalk() {
        return !player.simulatePlayerMove(player.getLocation().clone().add(1, 0, 0)).isCancelled();
    }

    private boolean canBreak() {
        Block block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(Material.STONE);
        BlockBreakEvent event = new BlockBreakEvent(block, player);
        server.getPluginManager().callEvent(event);
        return !event.isCancelled();
    }

    @Test
    void newPlayersHaveToAccept() {
        assertFalse(canWalk());
        assertFalse(canBreak());
        player.performCommand("rules");
        assertFalse(canWalk());
        player.performCommand("rules accept");
        assertTrue(canWalk());
        assertTrue(canBreak());
    }

    @Test
    void fallingAndLookingAroundIsFine() {
        assertFalse(player.simulatePlayerMove(player.getLocation().clone().subtract(0, 1, 0)).isCancelled());
    }

    @Test
    void newRulesHaveToBeAcceptedAgain() {
        player.performCommand("rules accept");
        plugin.getConfig().set("version", 2);
        plugin.onEnable();
        assertFalse(plugin.hasAccepted(player));
    }

    @Test
    void acceptingCanBeOptional() {
        plugin.getConfig().set("required", false);
        plugin.onEnable();
        assertTrue(canWalk());
        assertFalse(plugin.hasAccepted(player));
    }
}
