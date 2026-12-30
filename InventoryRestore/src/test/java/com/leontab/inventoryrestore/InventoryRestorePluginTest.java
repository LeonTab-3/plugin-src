package com.leontab.inventoryrestore;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryRestorePluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        InventoryRestorePlugin plugin = MockBukkit.load(InventoryRestorePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "inventoryrestore.use", true);
        friend = server.addPlayer("Friend");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void die() {
        friend.getInventory().clear();
        friend.getInventory().addItem(new ItemStack(Material.DIAMOND, 7));
        server.getPluginManager().callEvent(new PlayerDeathEvent(friend,
                new ArrayList<>(List.of(new ItemStack(Material.DIAMOND, 7))), 0, "died"));
        friend.getInventory().clear();
    }

    private String restore(String text) {
        player.performCommand("restoreinv " + text);
        return player.nextMessage();
    }

    @Test
    void itemsComeBackOnce() {
        assertEquals("§cNo lost items of Friend are saved.", restore("Friend"));
        die();
        die();
        assertEquals("§6Deaths of Friend:", restore("Friend"));
        assertTrue(player.nextMessage().endsWith(", 1 stacks"));
        player.nextMessage();
        assertEquals("§aFriend has the items back.", restore("Friend 1"));
        assertTrue(friend.getInventory().contains(Material.DIAMOND, 7));
        assertEquals("§cThere is no death with this number.", restore("Friend 1"));
    }

    @Test
    void onlyFiveAreKept() {
        for (int i = 0; i < 7; i++) {
            die();
        }
        assertEquals("§cThere is no death with this number.", restore("Friend 2"));
        assertEquals("§aFriend has the items back.", restore("Friend 3"));
    }
}
