package com.leontab.horsestats;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HorseStatsPluginTest {

    private ServerMock server;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        MockBukkit.load(HorseStatsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void showsTheValuesOfTheHorse() {
        Horse horse = (Horse) player.getWorld().spawnEntity(player.getLocation(), EntityType.HORSE);
        horse.setJumpStrength(1);
        horse.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED).setBaseValue(0.225);
        horse.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(15);
        horse.addPassenger(player);
        player.performCommand("horsestats");
        assertTrue(player.nextMessage().contains("Your horse"));
        String speed = player.nextMessage();
        assertTrue(speed.contains("9.5 blocks per second") && speed.contains("(50%)"), speed);
        String jump = player.nextMessage();
        assertTrue(jump.contains("5.3 blocks") && jump.contains("(100%)"), jump);
        String health = player.nextMessage();
        assertTrue(health.contains("7.5 hearts") && health.contains("(0%)"), health);
    }

    @Test
    void needsAHorse() {
        player.performCommand("horsestats");
        assertTrue(player.nextMessage().contains("Sit on a horse"));
    }
}
