package com.leontab.coupons;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CouponsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        CouponsPlugin plugin = MockBukkit.load(CouponsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "coupons.manage", true);
        player.getInventory().setItemInMainHand(new ItemStack(Material.EMERALD, 5));
        player.performCommand("coupon create SUMMER 2");
        player.nextMessage();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String redeem(PlayerMock who) {
        who.performCommand("redeem summer");
        return who.nextMessage();
    }

    @Test
    void everybodyOnce() {
        PlayerMock one = server.addPlayer();
        assertEquals("§aHere is your present!", redeem(one));
        assertTrue(one.getInventory().contains(Material.EMERALD, 5));
        assertEquals("§cYou already used this code.", redeem(one));
        assertEquals("§aHere is your present!", redeem(server.addPlayer()));
        assertEquals("§cThis code does not work.", redeem(server.addPlayer()));
    }

    @Test
    void deletedCodesStopWorking() {
        player.performCommand("coupon delete summer");
        player.nextMessage();
        assertEquals("§cThis code does not work.", redeem(player));
    }
}
