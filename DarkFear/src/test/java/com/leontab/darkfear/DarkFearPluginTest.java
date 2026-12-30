package com.leontab.darkfear;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DarkFearPluginTest {

    private ServerMock server;
    private DarkFearPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DarkFearPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void wait(int seconds, int light) {
        for (int i = 0; i < seconds; i++) {
            plugin.check(player, light);
        }
    }

    @Test
    void theDarkHurtsAfterAWhile() {
        wait(14, 0);
        assertEquals("§8Something is here. Make light!", player.nextMessage());
        assertEquals(20, player.getHealth());
        wait(1, 0);
        assertEquals(19, player.getHealth());
        wait(300, 0);
        assertTrue(player.getHealth() > 0);
    }

    @Test
    void lightHelps() {
        wait(14, 0);
        wait(1, 3);
        wait(14, 0);
        player.getInventory().setItemInMainHand(new ItemStack(Material.TORCH));
        wait(100, 0);
        assertEquals(20, player.getHealth());
    }
}
