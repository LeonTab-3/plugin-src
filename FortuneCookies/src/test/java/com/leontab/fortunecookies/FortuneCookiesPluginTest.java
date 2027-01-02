package com.leontab.fortunecookies;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FortuneCookiesPluginTest {

    private ServerMock server;
    private FortuneCookiesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(FortuneCookiesPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void eat(Material food) {
        server.getPluginManager().callEvent(new PlayerItemConsumeEvent(player, new ItemStack(food),
                EquipmentSlot.HAND));
    }

    @Test
    void onlyCookiesHaveMessages() {
        plugin.getConfig().set("chance", 100);
        eat(Material.BREAD);
        assertNull(player.nextMessage());
        eat(Material.COOKIE);
        assertTrue(player.nextMessage().startsWith("§6There is a message in the cookie: §o"));
        plugin.getConfig().set("chance", 0);
        eat(Material.COOKIE);
        assertNull(player.nextMessage());
    }

    @Test
    void noMessagesAreNoProblem() {
        plugin.getConfig().set("chance", 100);
        plugin.getConfig().set("messages", List.of());
        eat(Material.COOKIE);
        assertNull(player.nextMessage());
    }
}
