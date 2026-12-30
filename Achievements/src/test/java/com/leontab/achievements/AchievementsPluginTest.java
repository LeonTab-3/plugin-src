package com.leontab.achievements;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AchievementsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(AchievementsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void mine(int blocks) {
        for (int i = 0; i < blocks; i++) {
            server.getPluginManager().callEvent(new BlockBreakEvent(player.getWorld().getBlockAt(0, 1, 0), player));
        }
    }

    @Test
    void levelsGiveDiamonds() {
        mine(99);
        assertNull(player.nextMessage());
        mine(1);
        assertEquals("§6Player reached mined level 1!", player.nextMessage());
        assertEquals(1, Diamonds.count(player));
        mine(1);
        assertNull(player.nextMessage());
        player.performCommand("achievements");
        ItemStack icon = player.getOpenInventory().getTopInventory().getItem(10);
        assertEquals("§fMined: 101", icon.getItemMeta().getDisplayName());
        assertEquals("§7Next level at 1000", icon.getItemMeta().getLore().get(1));
    }

    @Test
    void creativeDoesNotCount() {
        player.setGameMode(GameMode.CREATIVE);
        mine(100);
        assertNull(player.nextMessage());
    }
}
