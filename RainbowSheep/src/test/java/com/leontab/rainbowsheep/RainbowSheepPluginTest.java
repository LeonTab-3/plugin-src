package com.leontab.rainbowsheep;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.DyeColor;
import org.bukkit.entity.Item;
import org.bukkit.entity.Sheep;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RainbowSheepPluginTest {

    private ServerMock server;
    private RainbowSheepPlugin plugin;
    private PlayerMock player;
    private Sheep sheep;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(RainbowSheepPlugin.class);
        player = server.addPlayer("Player");
        sheep = player.getWorld().spawn(player.getLocation(), Sheep.class);
        sheep.setColor(DyeColor.WHITE);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void rainbowSheepChange() {
        server.getScheduler().performTicks(20);
        assertEquals(DyeColor.WHITE, sheep.getColor());
        plugin.makeRainbow(sheep);
        server.getScheduler().performTicks(20);
        assertEquals(DyeColor.ORANGE, sheep.getColor());
        assertEquals(DyeColor.WHITE, RainbowSheepPlugin.next(DyeColor.BLACK));
    }

    @Test
    void theyDropEverything() {
        plugin.makeRainbow(sheep);
        server.getPluginManager().callEvent(new PlayerShearEntityEvent(player, sheep));
        assertEquals(16, player.getWorld().getEntitiesByClass(Item.class).size());
    }
}
