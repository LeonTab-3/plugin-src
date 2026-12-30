package com.leontab.boatrace;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.entity.Boat;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BoatRacePluginTest {

    private ServerMock server;
    private BoatRacePlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(BoatRacePlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "boatrace.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("boatrace");
        friend.performCommand("boatrace");
        player.performCommand("boatrace start");
        game = plugin.game;
        heard(player);
        heard(friend);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private static List<String> heard(PlayerMock who) {
        List<String> texts = new ArrayList<>();
        for (String text = who.nextMessage(); text != null; text = who.nextMessage()) {
            texts.add(text);
        }
        return texts;
    }

    @Test
    void theFinishLineWins() {
        Boat boat = (Boat) player.getVehicle();
        Location from = boat.getLocation();
        server.getPluginManager().callEvent(new VehicleMoveEvent(boat, from, from.clone().add(0, 0, 60)));
        assertTrue(game.isRunning());
        server.getPluginManager().callEvent(new VehicleMoveEvent(boat, from, from.clone().add(0, 0, 124)));
        assertTrue(heard(friend).contains("§6Player won Boat Race!"));
        assertTrue(boat.isDead());
    }

    @Test
    void gapsChangeTheSide() {
        for (int seed = 0; seed < 100; seed++) {
            List<Integer> gaps = Game.gaps(8, new Random(seed));
            assertEquals(8, gaps.size());
            for (int i = 0; i < 8; i++) {
                assertTrue(gaps.get(i) >= 0 && gaps.get(i) + 3 < Game.WIDTH);
                assertTrue(i == 0 || Math.abs(gaps.get(i) - gaps.get(i - 1)) >= 4);
            }
        }
    }
}
