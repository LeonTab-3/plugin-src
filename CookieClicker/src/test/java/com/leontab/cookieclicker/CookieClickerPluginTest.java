package com.leontab.cookieclicker;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.inventory.ClickType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CookieClickerPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Bakery bakery;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(CookieClickerPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("cookieclicker");
        bakery = (Bakery) player.getOpenInventory().getTopInventory().getHolder();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aSpoonMakesClicksBetter() {
        for (int i = 0; i < 15; i++) {
            bakery.click(player, Bakery.COOKIE, false);
        }
        bakery.click(player, Bakery.FIRST_HELPER, false);
        assertEquals(0, bakery.data[0]);
        assertEquals(17, bakery.price(Bakery.Helper.SPOON));
        bakery.click(player, Bakery.COOKIE, false);
        assertEquals(2, bakery.data[0]);
        bakery.click(player, Bakery.FIRST_HELPER + 1, false); // Too expensive
        assertEquals(0, bakery.data[3]);
    }

    @Test
    void twoFastClicksAreNotThree() {
        player.simulateInventoryClick(Bakery.COOKIE);
        player.simulateInventoryClick(Bakery.COOKIE);
        player.simulateInventoryClick(player.getOpenInventory(), ClickType.DOUBLE_CLICK, Bakery.COOKIE);
        assertEquals(2, bakery.data[0]);
    }

    @Test
    void helpersBakeWithoutClicks() {
        bakery.data[4] = 2;
        bakery.update(bakery.data[1] + 10_000);
        assertEquals(160, bakery.data[0]);
        long hours = 100 * 3_600_000L;
        bakery.update(bakery.data[1] + hours);
        assertEquals(160 + 8 * 3600 * 16, bakery.data[0]);
    }

    @Test
    void theBakeryIsSaved() {
        bakery.click(player, Bakery.COOKIE, false);
        player.closeInventory();
        player.performCommand("cookieclicker");
        bakery = (Bakery) player.getOpenInventory().getTopInventory().getHolder();
        assertEquals(1, bakery.data[0]);
    }
}
