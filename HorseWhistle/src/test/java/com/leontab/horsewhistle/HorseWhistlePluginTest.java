package com.leontab.horsewhistle;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HorseWhistlePluginTest {

    private ServerMock server;
    private HorseWhistlePlugin plugin;
    private PlayerMock player;
    private Horse horse;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(HorseWhistlePlugin.class);
        player = server.addPlayer("Player");
        horse = (Horse) player.getWorld().spawnEntity(new Location(player.getWorld(), 100, 5, 0), EntityType.HORSE);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void onlyTheOwnerCanCall() {
        plugin.remember(player, horse);
        player.performCommand("whistle");
        assertEquals("§cYour horse does not hear you.", player.nextMessage());
        horse.setOwner(player);
        plugin.remember(player, horse);
        player.performCommand("whistle");
        assertEquals("§aHere it is!", player.nextMessage());
        assertEquals(player.getLocation(), horse.getLocation());
    }

    @Test
    void nobodyIsThrownOff() {
        horse.setOwner(player);
        plugin.remember(player, horse);
        PlayerMock friend = server.addPlayer("Friend");
        horse.addPassenger(friend);
        player.performCommand("whistle");
        assertEquals("§cSomebody is riding it.", player.nextMessage());
    }
}
