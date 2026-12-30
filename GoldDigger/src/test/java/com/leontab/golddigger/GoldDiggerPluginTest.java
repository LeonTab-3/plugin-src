package com.leontab.golddigger;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GoldDiggerPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private Mine game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(GoldDiggerPlugin.class);
        player = server.addPlayer("Player");
        player.performCommand("golddigger");
        game = (Mine) player.getOpenInventory().getTopInventory().getHolder();
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 4));
        game.click(player, Mine.CHEST, false);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int gold(int start) {
        int field = start;
        while (game.creepers.contains(field)) {
            field++;
        }
        return field;
    }

    @Test
    void goldMakesThePrizeBigger() {
        assertEquals(0, Diamonds.count(player));
        int first = gold(0);
        game.click(player, Mine.slot(first), false);
        game.click(player, Mine.slot(gold(first + 1)), false);
        game.click(player, Mine.CHEST, false);
        assertEquals("§aYou take 6 diamonds out of the mine.", player.nextMessage());
        assertEquals(6, Diamonds.count(player));
    }

    @Test
    void aCreeperTakesAll() {
        game.click(player, Mine.slot(game.creepers.iterator().next()), false);
        assertEquals("§cA creeper! The prize is gone.", player.nextMessage());
        player.closeInventory();
        assertEquals(0, Diamonds.count(player));
    }

    @Test
    void theStakeComesBackWhenYouLeave() {
        player.closeInventory();
        assertEquals(4, Diamonds.count(player));
    }
}
