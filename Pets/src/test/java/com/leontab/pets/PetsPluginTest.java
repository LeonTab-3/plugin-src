package com.leontab.pets;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Cow;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PetsPluginTest {

    private ServerMock server;
    private PetsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PetsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "pets.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void aPetComesAndGoes() {
        player.performCommand("pet chicken &6Sir Cluck");
        Animals pet = plugin.petOf(player);
        assertInstanceOf(Chicken.class, pet);
        assertEquals("§6Sir Cluck", pet.getCustomName());
        assertFalse(pet.isAdult());
        player.performCommand("pet off");
        assertNull(plugin.petOf(player));
        assertTrue(pet.isDead());
    }

    @Test
    void thereIsOnlyOnePetPerPlayer() {
        player.performCommand("pet chicken");
        Animals first = plugin.petOf(player);
        player.performCommand("pet cow");
        assertTrue(first.isDead());
        assertInstanceOf(Cow.class, plugin.petOf(player));
        assertEquals("Player's pet", plugin.petOf(player).getCustomName());
    }

    @Test
    void nobodyCanUseAPet() {
        player.performCommand("pet cow");
        PlayerInteractEntityEvent click = new PlayerInteractEntityEvent(player, plugin.petOf(player));
        server.getPluginManager().callEvent(click);
        assertTrue(click.isCancelled());
    }

    @Test
    void thePetLeavesWithThePlayer() {
        player.performCommand("pet pig");
        Animals pet = plugin.petOf(player);
        player.disconnect();
        assertTrue(pet.isDead());
    }

    @Test
    void unknownPetsDoNotExist() {
        player.performCommand("pet dragon");
        assertNull(plugin.petOf(player));
    }
}
