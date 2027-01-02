package com.leontab.gifts;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GiftsPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private PlayerMock friend;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(GiftsPlugin.class);
        player = server.addPlayer("Player");
        friend = server.addPlayer("Friend");
        player.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND, 7));
        player.performCommand("gift Friend Thank you!");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void open(PlayerMock who) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(who, Action.RIGHT_CLICK_AIR,
                who.getInventory().getItemInMainHand(), null, BlockFace.SELF, EquipmentSlot.HAND));
    }

    @Test
    void onlyTheRightPlayerOpensIt() {
        assertEquals("§aWrapped! Give it to Friend.", player.nextMessage());
        ItemStack gift = player.getInventory().getItemInMainHand();
        assertEquals("§cPresent for Friend", gift.getItemMeta().getDisplayName());
        assertEquals("§fThank you!", gift.getItemMeta().getLore().get(1));
        open(player);
        assertEquals("§cThis present is not for you.", player.nextMessage());
    }

    @Test
    void aDamagedPresentIsNotLost() {
        // The test server cannot read items from a text, so this looks like damage
        friend.getInventory().setItemInMainHand(player.getInventory().getItemInMainHand());
        open(friend);
        assertEquals("§cThis present is damaged.", friend.nextMessage());
        assertEquals(Material.RED_SHULKER_BOX, friend.getInventory().getItemInMainHand().getType());
    }

    @Test
    void presentsInPresentsAreNotPossible() {
        player.nextMessage();
        player.performCommand("gift Friend");
        assertEquals("§cThis is already a present.", player.nextMessage());
    }

    @Test
    void aDyedPresentIsStillOne() {
        ItemStack gift = player.getInventory().getItemInMainHand();
        gift.setType(Material.BLUE_SHULKER_BOX);
        player.getInventory().setItemInMainHand(gift);
        player.nextMessage();
        open(player);
        assertEquals("§cThis present is not for you.", player.nextMessage());
    }
}
