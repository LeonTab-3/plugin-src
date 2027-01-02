package com.leontab.shopkeepers;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShopKeepersPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        ShopKeepersPlugin plugin = MockBukkit.load(ShopKeepersPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "shopkeepers.manage", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void highPricesNeedTwoStacks() {
        MerchantRecipe cheap = ShopKeepersPlugin.trade(new ItemStack(Material.CAKE), 5);
        assertEquals(List.of(new ItemStack(Material.DIAMOND, 5)), cheap.getIngredients());
        assertEquals(Material.CAKE, cheap.getResult().getType());
        MerchantRecipe expensive = ShopKeepersPlugin.trade(new ItemStack(Material.BEACON), 100);
        assertEquals(List.of(new ItemStack(Material.DIAMOND, 64), new ItemStack(Material.DIAMOND, 36)),
                expensive.getIngredients());
    }

    @Test
    void withoutAShopNothingHappens() {
        player.performCommand("shopkeeper add 5");
        assertEquals("§cThere is no shopkeeper near you.", player.nextMessage());
        player.performCommand("shopkeeper remove");
        assertEquals("§cThere is no shopkeeper near you.", player.nextMessage());
    }
}
