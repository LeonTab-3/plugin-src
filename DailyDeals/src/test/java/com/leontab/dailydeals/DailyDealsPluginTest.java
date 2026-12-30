package com.leontab.dailydeals;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DailyDealsPluginTest {

    private ServerMock server;
    private DailyDealsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DailyDealsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theOffersChangeEveryDay() {
        assertEquals(5, plugin.offersOf(20_000).size());
        assertEquals(plugin.offersOf(20_000), plugin.offersOf(20_000));
        Set<List<DailyDealsPlugin.Offer>> different = new HashSet<>();
        for (long day = 0; day < 20; day++) {
            different.add(List.copyOf(plugin.offersOf(day)));
        }
        assertTrue(different.size() > 15);
    }

    @Test
    void buyingIsLimited() {
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 20));
        DailyDealsPlugin.Offer offer = new DailyDealsPlugin.Offer(new ItemStack(Material.SADDLE), 5);
        for (int i = 0; i < 3; i++) {
            plugin.buy(player, 1, 0, offer);
            assertEquals("§aBought for 5 diamonds.", player.nextMessage());
        }
        plugin.buy(player, 1, 0, offer);
        assertEquals("§cYou already bought this 3 times today.", player.nextMessage());
        plugin.buy(player, 2, 0, offer);
        assertEquals("§aBought for 5 diamonds.", player.nextMessage());
        plugin.buy(player, 2, 0, offer);
        assertEquals("§cYou need 5 diamonds.", player.nextMessage());
    }
}
