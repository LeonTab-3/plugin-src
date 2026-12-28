package com.leontab.mailbox;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MailboxPluginTest {

    private ServerMock server;
    private MailboxPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock(new ItemLoadingServer());
        plugin = MockBukkit.load(MailboxPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void sendDiamonds() {
        alice.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND, 7));
        alice.performCommand("mail item Bob");
    }

    @Test
    void lettersArrive() {
        alice.performCommand("mail send Bob Meet me at spawn");
        assertEquals(1, plugin.countMails(bob.getUniqueId()));
        bob.nextMessage(); // "You have mail"
        bob.performCommand("mail");
        assertEquals("§6Alice: §fMeet me at spawn", bob.nextMessage());
        assertEquals(0, plugin.countMails(bob.getUniqueId()));
    }

    @Test
    void itemsAreMovedNotCopied() {
        sendDiamonds();
        assertFalse(alice.getInventory().contains(Material.DIAMOND));
        bob.performCommand("mail");
        bob.performCommand("mail");
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 7));
    }

    @Test
    void itemsWaitWhileTheInventoryIsFull() {
        sendDiamonds();
        for (int slot = 0; slot < bob.getInventory().getSize(); slot++) {
            bob.getInventory().setItem(slot, new ItemStack(Material.STONE, 64));
        }
        bob.performCommand("mail");
        assertEquals(1, plugin.countMails(bob.getUniqueId()));
        bob.getInventory().setItem(5, null);
        bob.performCommand("mail");
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 7));
    }

    @Test
    void itemsSurviveARestart() {
        sendDiamonds();
        plugin.onEnable();
        bob.performCommand("mail");
        assertTrue(bob.getInventory().contains(Material.DIAMOND, 7));
    }

    @Test
    void unknownPlayersAndFullMailboxesKeepTheItem() {
        alice.getInventory().setItemInMainHand(new ItemStack(Material.DIAMOND, 7));
        alice.performCommand("mail item Nobody");
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 7));
        for (int i = 0; i < 25; i++) {
            alice.performCommand("mail send Bob Hi");
        }
        assertEquals(20, plugin.countMails(bob.getUniqueId()));
        alice.performCommand("mail item Bob");
        assertTrue(alice.getInventory().contains(Material.DIAMOND, 7));
    }
}
