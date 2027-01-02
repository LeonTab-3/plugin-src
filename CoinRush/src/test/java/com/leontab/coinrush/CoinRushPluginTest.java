package com.leontab.coinrush;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoinRushPluginTest {

    private ServerMock server;
    private CoinRushPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(CoinRushPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "coinrush.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("coinrush");
        friend.performCommand("coinrush");
        player.performCommand("coinrush start");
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

    private void collect(PlayerMock who, Material coin) {
        server.getPluginManager().callEvent(new EntityPickupItemEvent(who, game.drop(who.getLocation(), coin), 0));
    }

    @Test
    void theRichestWins() {
        collect(player, Material.GOLD_NUGGET);
        collect(player, Material.GOLD_NUGGET);
        collect(friend, Material.GOLD_INGOT);
        assertTrue(player.getInventory().isEmpty());
        server.getScheduler().performTicks(91 * 20);
        assertTrue(heard(player).contains("§6Friend won Coin Rush!"));
        assertEquals(0, player.getWorld().getEntitiesByClass(Item.class).stream().filter(item -> !item.isDead())
                .count());
    }

    @Test
    void viewersGetNothing() {
        PlayerMock viewer = server.addPlayer("Viewer");
        collect(viewer, Material.DIAMOND);
        assertTrue(viewer.getInventory().isEmpty());
        assertFalse(game.points.containsKey(viewer));
        collect(friend, Material.DIAMOND);
        assertEquals(10, game.points.get(friend));
    }
}
