package com.leontab.weatherbottles;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.WorldMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeatherBottlesPluginTest {

    private ServerMock server;
    private WeatherBottlesPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WeatherBottlesPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "weatherbottles.give", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theWeatherChanges() {
        World world = player.getWorld();
        plugin.change(world, "thunder");
        assertTrue(world.hasStorm() && world.isThundering());
        plugin.change(world, "rain");
        assertTrue(world.hasStorm() && !world.isThundering());
        player.performCommand("weatherbottle sun");
        player.nextMessage();
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
        assertFalse(world.hasStorm());
        assertEquals("§bPlayer opened a bottle of sun.", player.nextMessage());
    }

    @Test
    void theNetherHasNoWeather() {
        WorldMock nether = new WorldMock();
        nether.setEnvironment(World.Environment.NETHER);
        server.addWorld(nether);
        player.performCommand("weatherbottle rain");
        player.nextMessage();
        player.teleport(new Location(nether, 0, 60, 0));
        server.getPluginManager().callEvent(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR,
                player.getInventory().getItem(0), null, BlockFace.SELF, EquipmentSlot.HAND));
        assertEquals("§cThere is no weather here.", player.nextMessage());
        assertEquals(1, player.getInventory().getItem(0).getAmount());
        assertFalse(player.performCommand("weatherbottle snow"));
    }
}
