package com.leontab.invisframes;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.ItemFrame;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.*;

class InvisFramesPluginTest {

    private ServerMock server;
    private PlayerMock player;
    // MockBukkit has no item frames, so this one only knows what the plugin needs
    private ItemFrame frame;
    private boolean visible = true;
    private ItemStack content = new ItemStack(Material.DIAMOND);

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        InvisFramesPlugin plugin = MockBukkit.load(InvisFramesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "invisframes.use", true);
        player.setSneaking(true);
        player.getInventory().setItemInMainHand(new ItemStack(Material.SHEARS));
        frame = (ItemFrame) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{ItemFrame.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "isVisible" -> visible;
                    case "setVisible" -> {
                        visible = (boolean) args[0];
                        yield null;
                    }
                    case "getItem" -> content;
                    case "isValid" -> true;
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void click() {
        server.getPluginManager().callEvent(new PlayerInteractEntityEvent(player, frame));
    }

    @Test
    void shearsToggleTheFrame() {
        click();
        assertFalse(visible);
        click();
        assertTrue(visible);
    }

    @Test
    void sneakingAndShearsAreNeeded() {
        player.setSneaking(false);
        click();
        assertTrue(visible);
        player.setSneaking(true);
        player.getInventory().setItemInMainHand(null);
        click();
        assertTrue(visible);
    }

    @Test
    void emptyFramesStayVisible() {
        content = new ItemStack(Material.AIR);
        click();
        assertTrue(visible);
    }

    @Test
    void theFrameComesBackWhenTheItemIsTaken() {
        click();
        server.getPluginManager().callEvent(new EntityDamageByEntityEvent(player, frame,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1));
        content = new ItemStack(Material.AIR);
        server.getScheduler().performOneTick();
        assertTrue(visible);
    }
}
