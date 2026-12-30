package com.leontab.horsebets;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HorseBetsPluginTest {

    private ServerMock server;
    private HorseBetsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HorseBetsPlugin.class);
        player = server.addPlayer("Player");
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 10));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String bet(String text) {
        player.performCommand("horsebet " + text);
        return player.nextMessage();
    }

    @Test
    void theRightHorsePays() {
        assertEquals("§aYou bet 4 on Pepper.", bet("3 4"));
        player.nextMessage();
        assertEquals("§cYou already have a bet.", bet("2 1"));
        assertEquals(6, Diamonds.count(player));
        plugin.finish(2);
        assertEquals("§6Pepper wins the race!", player.nextMessage());
        assertEquals("§aYou win 16 diamonds!", player.nextMessage());
        assertEquals(22, Diamonds.count(player));
    }

    @Test
    void everyRaceEnds() {
        bet("1 10");
        server.getScheduler().performTicks(30 * 20 + 100 * 20);
        boolean isOver = false;
        for (String text = player.nextMessage(); text != null; text = player.nextMessage()) {
            isOver |= text.endsWith(" wins the race!");
        }
        assertTrue(isOver);
        int now = Diamonds.count(player);
        assertTrue(now == 0 || now == 40);
    }

    @Test
    void limitsAreChecked() {
        assertEquals("§cThe highest bet is 32 diamonds.", bet("1 33"));
        assertEquals("§cYou need 11 diamonds.", bet("1 11"));
        assertEquals("§a" + "=".repeat(5) + "§7" + "-".repeat(15), HorseBetsPlugin.track(5));
    }
}
