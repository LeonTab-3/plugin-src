package com.leontab.animalnames;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Cow;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnimalNamesPluginTest {

    private ServerMock server;
    private AnimalNamesPlugin plugin;
    private PlayerMock player;
    private Cow mother;
    private Cow father;
    private Cow baby;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(AnimalNamesPlugin.class);
        player = server.addPlayer("Player");
        mother = player.getWorld().spawn(player.getLocation(), Cow.class);
        father = player.getWorld().spawn(player.getLocation(), Cow.class);
        baby = player.getWorld().spawn(player.getLocation(), Cow.class);
        plugin.getConfig().set("names", List.of("Luna"));
        mother.setCustomName("Bella");
        server.getPluginManager().callEvent(new EntityBreedEvent(baby, mother, father, player, null, 3));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void babiesHaveAName() {
        assertEquals("§dSay hello to Luna!", player.nextMessage());
        assertEquals("Luna", baby.getCustomName());
    }

    @Test
    void theParentsAreRemembered() {
        player.nextMessage();
        server.getPluginManager().callEvent(new PlayerInteractEntityEvent(player, baby, EquipmentSlot.HAND));
        assertNull(player.nextMessage());
        player.setSneaking(true);
        server.getPluginManager().callEvent(new PlayerInteractEntityEvent(player, baby, EquipmentSlot.HAND));
        assertEquals("§dLuna is 0 days old. The parents are Bella and a wild cow.", player.nextMessage());
        server.getPluginManager().callEvent(new PlayerInteractEntityEvent(player, mother, EquipmentSlot.HAND));
        assertNull(player.nextMessage());
    }
}
