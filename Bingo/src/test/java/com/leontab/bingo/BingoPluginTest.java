package com.leontab.bingo;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BingoPluginTest {

    private ServerMock server;
    private BingoPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BingoPlugin.class);
        player = server.addPlayer("Player");
        player.setOp(true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void collect(int... indexes) {
        List<Material> items = plugin.getCard().items();
        for (int index : indexes) {
            player.getInventory().addItem(new ItemStack(items.get(index)));
        }
        server.getScheduler().performTicks(20);
    }

    private boolean hasWon() {
        return plugin.getCard() == null && player.getInventory().contains(Material.DIAMOND, 5);
    }

    @Test
    void diagonalWins() {
        player.performCommand("bingo start");
        assertEquals(9, Set.copyOf(plugin.getCard().items()).size());
        collect(0, 1, 4);
        assertFalse(hasWon());
        collect(8);
        assertTrue(hasWon());
    }

    @Test
    void usedItemsStillCount() {
        player.performCommand("bingo start");
        collect(3);
        player.getInventory().clear();
        collect(4);
        player.getInventory().clear();
        collect(5);
        assertTrue(hasWon());
    }

    @Test
    void itemsFromBeforeDoNotCount() {
        for (String name : plugin.getConfig().getStringList("items")) {
            player.getInventory().addItem(new ItemStack(Material.valueOf(name)));
        }
        player.performCommand("bingo start");
        server.getScheduler().performTicks(40);
        assertNotNull(plugin.getCard());
        player.getInventory().clear();
        server.getScheduler().performTicks(20);
        collect(0, 1, 2);
        assertTrue(hasWon());
    }

    @Test
    void cardCannotBeEmptied() {
        player.performCommand("bingo start");
        player.performCommand("bingo");
        assertTrue(player.simulateInventoryClick(3).isCancelled());
    }

    @Test
    void onlyLinesWin() {
        BingoCard card = new BingoCard(List.of(Material.BREAD, Material.BUCKET, Material.COMPASS, Material.CLOCK,
                Material.TNT, Material.BOW, Material.CAKE, Material.LEVER, Material.BOOK));
        assertTrue(card.isWon(EnumSet.of(Material.COMPASS, Material.BOW, Material.BOOK)));
        assertTrue(card.isWon(EnumSet.of(Material.COMPASS, Material.TNT, Material.CAKE)));
        assertFalse(card.isWon(EnumSet.of(Material.BREAD, Material.BUCKET, Material.CLOCK, Material.TNT)));
    }
}
