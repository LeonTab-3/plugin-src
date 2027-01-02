package com.leontab.autographs;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AutographsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock star;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(AutographsPlugin.class);
        player = server.addPlayer("Player");
        star = server.addPlayer("Star");
        player.getInventory().setItemInMainHand(new ItemStack(Material.IRON_SWORD));
        player.performCommand("autograph Star");
        player.nextMessage();
        star.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theNameIsWrittenOnce() {
        star.performCommand("autograph accept");
        assertEquals("§aStar signed your item!", player.nextMessage());
        ItemStack sword = player.getInventory().getItemInMainHand();
        assertTrue(sword.getItemMeta().getLore().get(0).startsWith("§6§oSigned by Star, 20"));
        star.nextMessage();
        player.performCommand("autograph Star");
        star.nextMessage();
        star.performCommand("autograph accept");
        assertEquals("§cThere is no room for your name.", star.nextMessage());
        star.performCommand("autograph accept");
        assertEquals("§cNobody has asked you.", star.nextMessage());
    }

    @Test
    void badRequestsAreRefused() {
        player.performCommand("autograph Player");
        assertEquals("§cAsk another player who is online.", player.nextMessage());
        player.getInventory().setItemInMainHand(null);
        player.performCommand("autograph Star");
        assertEquals("§cHold the item for the autograph.", player.nextMessage());
        star.performCommand("autograph accept");
        assertEquals("§cPlayer holds nothing.", star.nextMessage());
        assertNull(player.nextMessage());
    }
}
