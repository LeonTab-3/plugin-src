package com.leontab.quickhelp;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuickHelpPluginTest {

    private PlayerMock admin;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        ServerMock server = MockBukkit.mock();
        QuickHelpPlugin plugin = MockBukkit.load(QuickHelpPlugin.class);
        admin = server.addPlayer("Admin");
        bob = server.addPlayer("Bob");
        for (String command : new String[]{"heal", "feed", "repair", "nightvision"}) {
            admin.addAttachment(plugin, "quickhelp." + command, true);
        }
        admin.setHealth(5);
        bob.setHealth(5);
        bob.setFoodLevel(3);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void healingWorksForBoth() {
        admin.performCommand("heal");
        assertEquals(20, admin.getHealth());
        assertEquals(5, bob.getHealth());
        admin.performCommand("heal Bob");
        assertEquals(20, bob.getHealth());
        assertEquals(20, bob.getFoodLevel());
    }

    @Test
    void feedingDoesNotHeal() {
        admin.performCommand("feed Bob");
        assertEquals(20, bob.getFoodLevel());
        assertEquals(5, bob.getHealth());
    }

    @Test
    void itemsAreRepaired() {
        ItemStack sword = new ItemStack(Material.IRON_SWORD);
        Damageable meta = (Damageable) sword.getItemMeta();
        meta.setDamage(100);
        sword.setItemMeta(meta);
        admin.getInventory().setItemInMainHand(sword);
        admin.performCommand("repair");
        assertEquals(0, ((Damageable) admin.getInventory().getItemInMainHand().getItemMeta()).getDamage());
    }

    @Test
    void nightVisionCanBeTurnedOff() {
        admin.performCommand("nightvision");
        assertTrue(admin.hasPotionEffect(PotionEffectType.NIGHT_VISION));
        admin.performCommand("nightvision");
        assertFalse(admin.hasPotionEffect(PotionEffectType.NIGHT_VISION));
    }
}
