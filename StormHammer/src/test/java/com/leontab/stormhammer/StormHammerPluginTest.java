package com.leontab.stormhammer;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StormHammerPluginTest {

    private ServerMock server;
    private StormHammerPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(StormHammerPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "stormhammer.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theOwnerIsSafe() {
        Entity lightning = player.getWorld().spawnEntity(player.getLocation(), EntityType.ARROW);
        lightning.getPersistentDataContainer().set(new NamespacedKey(plugin, "owner"), PersistentDataType.STRING,
                player.getUniqueId().toString());
        PlayerMock other = server.addPlayer();
        for (PlayerMock victim : List.of(player, other)) {
            EntityDamageByEntityEvent event = new EntityDamageByEntityEvent(lightning, victim,
                    EntityDamageEvent.DamageCause.LIGHTNING, 5);
            server.getPluginManager().callEvent(event);
            assertEquals(victim == player, event.isCancelled());
        }
    }

    @Test
    void theCommandGivesTheHammer() {
        player.performCommand("stormhammer");
        assertEquals(Material.IRON_AXE, player.getInventory().getItem(0).getType());
        player.performCommand("stormhammer Nobody");
        player.nextMessage();
        assertEquals("§cNobody is not online.", player.nextMessage());
    }
}
