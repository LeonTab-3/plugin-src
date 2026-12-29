package com.leontab.auctionhouse;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

class AuctionHousePluginTest {

    private ServerMock server;
    private AuctionHousePlugin plugin;
    private PlayerMock seller;
    private PlayerMock buyer;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock(new ItemLoadingServer());
        plugin = MockBukkit.load(AuctionHousePlugin.class);
        seller = server.addPlayer("Seller");
        buyer = server.addPlayer("Buyer");
        buyer.getInventory().addItem(new ItemStack(Material.DIAMOND, 10));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void sell(String price) {
        seller.getInventory().setItemInMainHand(new ItemStack(Material.ELYTRA));
        seller.performCommand("ah sell " + price);
    }

    private static boolean has(PlayerMock player, Material material, int amount) {
        return player.getInventory().containsAtLeast(new ItemStack(material), amount);
    }

    @Test
    void buyerPaysTheSeller() {
        sell("4");
        assertFalse(has(seller, Material.ELYTRA, 1));
        buyer.performCommand("ah");
        assertTrue(buyer.simulateInventoryClick(0).isCancelled());
        assertTrue(has(buyer, Material.ELYTRA, 1));
        assertFalse(has(buyer, Material.DIAMOND, 7));
        assertTrue(has(seller, Material.DIAMOND, 4));
        assertTrue(plugin.getOffers().isEmpty());
        // The text of the menu must not stay on the item
        assertTrue(buyer.getInventory().contains(new ItemStack(Material.ELYTRA)));
    }

    @Test
    void itemIsOnlySoldOnce() {
        PlayerMock second = server.addPlayer("Second");
        second.getInventory().addItem(new ItemStack(Material.DIAMOND, 10));
        sell("4");
        buyer.performCommand("ah");
        second.performCommand("ah");
        buyer.simulateInventoryClick(0);
        second.simulateInventoryClick(0);
        assertFalse(has(second, Material.ELYTRA, 1));
        assertTrue(has(second, Material.DIAMOND, 10));
    }

    @Test
    void tooExpensiveItemsStay() {
        sell("11");
        buyer.performCommand("ah");
        buyer.simulateInventoryClick(0);
        assertTrue(has(buyer, Material.DIAMOND, 10));
        assertEquals(1, plugin.getOffers().size());
    }

    @Test
    void sellerTakesTheItemBackForFree() {
        sell("4");
        seller.performCommand("ah");
        seller.simulateInventoryClick(0);
        assertTrue(has(seller, Material.ELYTRA, 1));
        assertTrue(plugin.getOffers().isEmpty());
    }

    @Test
    void offlineSellerIsPaidLater() {
        sell("4");
        seller.disconnect();
        buyer.performCommand("ah");
        buyer.simulateInventoryClick(0);
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        seller.reconnect();
        assertTrue(has(seller, Material.DIAMOND, 4));
    }

    @Test
    void deadSellerFindsThePayOnTheGround() {
        sell("4");
        seller.setHealth(0);
        buyer.performCommand("ah");
        buyer.simulateInventoryClick(0);
        assertFalse(has(seller, Material.DIAMOND, 1));
        assertEquals(4, seller.getWorld().getEntitiesByClass(Item.class).iterator().next().getItemStack().getAmount());
    }

    @Test
    void offersSurviveARestart() {
        sell("4");
        server.getPluginManager().disablePlugin(plugin);
        server.getPluginManager().enablePlugin(plugin);
        assertEquals(1, plugin.getOffers().size());
        assertEquals(Material.ELYTRA, plugin.getOffers().get(0).item().getType());
    }

    @Test
    void wrongPricesAreRejected() {
        sell("0");
        sell("-5");
        sell("1001");
        sell("cheap");
        assertTrue(plugin.getOffers().isEmpty());
        assertTrue(has(seller, Material.ELYTRA, 1));
    }

    @Test
    void aDamagedFileIsKept() throws IOException {
        plugin.getDataFolder().mkdirs();
        Files.writeString(new File(plugin.getDataFolder(), "offers.yml").toPath(), "a: [broken");
        plugin.onEnable();
        String[] kept = plugin.getDataFolder().list((folder, name) -> name.startsWith("offers.yml.broken-"));
        assertEquals(1, kept.length);
    }
}
