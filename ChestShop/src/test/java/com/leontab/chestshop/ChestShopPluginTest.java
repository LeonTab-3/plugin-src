package com.leontab.chestshop;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Container;
import org.bukkit.block.Sign;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChestShopPluginTest {

    private ServerMock server;
    private ChestShopPlugin plugin;
    private PlayerMock seller;
    private PlayerMock buyer;
    private Block chest;
    private Block sign;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(ChestShopPlugin.class);
        seller = server.addPlayer("Seller");
        buyer = server.addPlayer("Buyer");
        chest = seller.getWorld().getBlockAt(0, 50, 0);
        sign = chest.getRelative(BlockFace.NORTH);

        chest.setType(Material.CHEST);
        server.getPluginManager().callEvent(new BlockPlaceEvent(chest, chest.getState(),
                chest.getRelative(BlockFace.DOWN), new ItemStack(Material.CHEST), seller, true, EquipmentSlot.HAND));
        sign.setType(Material.OAK_WALL_SIGN);
        WallSign data = (WallSign) sign.getBlockData();
        data.setFacing(BlockFace.NORTH);
        sign.setBlockData(data);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void writeSign(PlayerMock player, String... lines) {
        SignChangeEvent event = new SignChangeEvent(sign, player, lines);
        server.getPluginManager().callEvent(event);
        Sign state = (Sign) sign.getState();
        for (int i = 0; i < 4; i++) {
            state.setLine(i, event.getLine(i));
        }
        state.update();
        server.getScheduler().performOneTick();
    }

    private void openShop() {
        writeSign(seller, "[Shop]", "16 dirt", "2 DIAMOND", "");
    }

    private Inventory stock() {
        return ((Container) chest.getState()).getInventory();
    }

    private PlayerInteractEvent click(PlayerMock player, Block block) {
        PlayerInteractEvent event = new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, null, block,
                BlockFace.NORTH, EquipmentSlot.HAND);
        server.getPluginManager().callEvent(event);
        return event;
    }

    @Test
    void buyingSwapsTheItems() {
        openShop();
        stock().addItem(new ItemStack(Material.DIRT, 20));
        buyer.getInventory().addItem(new ItemStack(Material.DIAMOND, 5));

        click(buyer, sign);
        assertTrue(buyer.getInventory().contains(Material.DIRT, 16));
        assertTrue(buyer.getInventory().contains(Material.DIAMOND, 3));
        assertTrue(stock().contains(Material.DIRT, 4));
        assertTrue(stock().contains(Material.DIAMOND, 2));

        click(buyer, sign); // Sold out
        assertTrue(buyer.getInventory().contains(Material.DIAMOND, 3));
    }

    @Test
    void nothingMovesWithoutEnoughMoney() {
        openShop();
        stock().addItem(new ItemStack(Material.DIRT, 20));
        buyer.getInventory().addItem(new ItemStack(Material.DIAMOND, 1));
        click(buyer, sign);
        assertTrue(stock().contains(Material.DIRT, 20));
        assertTrue(buyer.getInventory().contains(Material.DIAMOND, 1));
    }

    @Test
    void onlyTheOwnerOpensAndBreaksTheShop() {
        openShop();
        assertTrue(click(buyer, chest).isCancelled());
        assertFalse(click(seller, chest).isCancelled());

        for (Block block : new Block[]{chest, sign}) {
            BlockBreakEvent byBuyer = new BlockBreakEvent(block, buyer);
            server.getPluginManager().callEvent(byBuyer);
            assertTrue(byBuyer.isCancelled());
            BlockBreakEvent bySeller = new BlockBreakEvent(block, seller);
            server.getPluginManager().callEvent(bySeller);
            assertFalse(bySeller.isCancelled());
        }
    }

    @Test
    void nobodyMakesAShopFromTheChestOfSomebodyElse() {
        writeSign(buyer, "[Shop]", "16 DIRT", "1 DIAMOND", "");
        assertNull(plugin.findShopSign(chest));
    }

    @Test
    void wrongTextMakesNoShop() {
        writeSign(seller, "[Shop]", "DIRT", "1 DIAMOND", "");
        assertNull(plugin.findShopSign(chest));
        writeSign(seller, "[Shop]", "16 DIRTT", "1 DIAMOND", "");
        assertNull(plugin.findShopSign(chest));
        writeSign(seller, "[Shop]", "100 DIRT", "1 DIAMOND", "");
        assertNull(plugin.findShopSign(chest));
    }

    @Test
    void pistonsCannotBreakTheSign() {
        openShop();
        BlockPistonExtendEvent event = new BlockPistonExtendEvent(sign.getRelative(BlockFace.WEST), List.of(sign),
                BlockFace.EAST);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
