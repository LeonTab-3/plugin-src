package com.leontab.woolgather;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WoolGatherPluginTest {

    private ServerMock server;
    private WoolGatherPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(WoolGatherPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "woolgather.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("woolgather");
        friend.performCommand("woolgather");
        player.performCommand("woolgather start");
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

    private void shear(DyeColor color) {
        server.getPluginManager().callEvent(new PlayerShearEntityEvent(player,
                game.spawn(player.getLocation(), color)));
    }

    @Test
    void colorsHaveValues() {
        shear(DyeColor.WHITE);
        shear(DyeColor.PINK);
        assertEquals(List.of("§a+1 (1)", "§a+5 (6)"), heard(player));
        server.getScheduler().performTicks(121 * 20);
        assertTrue(heard(friend).contains("§6Player won Wool Gather!"));
    }

    @Test
    void sheepDoNotEatTheWorld() {
        EntityChangeBlockEvent event = new EntityChangeBlockEvent(game.spawn(player.getLocation(), DyeColor.WHITE),
                player.getWorld().getBlockAt(0, 4, 0), Material.DIRT.createBlockData());
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
