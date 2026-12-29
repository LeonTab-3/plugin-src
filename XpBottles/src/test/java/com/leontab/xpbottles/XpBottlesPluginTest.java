package com.leontab.xpbottles;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Throwing is tested by the player in .github/scripts/play.js. */
class XpBottlesPluginTest {

    private ServerMock server;
    private XpBottlesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(XpBottlesPlugin.class);
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void fill(int levels) {
        assertTrue(player.performCommand("bottlexp " + levels));
    }

    private Integer bottledPoints() {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.EXPERIENCE_BOTTLE) {
                return plugin.pointsIn(item);
            }
        }
        return null;
    }

    @Test
    void levelsGoIntoTheBottle() {
        player.setLevel(10);
        player.getInventory().addItem(new ItemStack(Material.GLASS_BOTTLE));
        fill(4);
        assertEquals(6, player.getLevel());
        // Level 10 is 160 points, and level 6 is 72
        assertEquals(88, bottledPoints());
        assertFalse(player.getInventory().contains(Material.GLASS_BOTTLE));
    }

    @Test
    void nobodyCanBottleMoreThanTheyHave() {
        player.setLevel(3);
        player.getInventory().addItem(new ItemStack(Material.GLASS_BOTTLE));
        fill(4);
        fill(-1);
        assertEquals(3, player.getLevel());
        assertNull(bottledPoints());
    }

    @Test
    void needsAnEmptyBottle() {
        player.setLevel(10);
        fill(4);
        assertEquals(10, player.getLevel());
        assertNull(bottledPoints());
    }

    @Test
    void normalBottlesStayNormal() {
        assertNull(plugin.pointsIn(new ItemStack(Material.EXPERIENCE_BOTTLE)));
    }
}
