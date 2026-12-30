package com.leontab.potionwars;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PotionWarsPluginTest {

    private ServerMock server;
    private PotionWarsPlugin plugin;
    private PlayerMock player;
    private PlayerMock friend;
    private Game game;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(PotionWarsPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "potionwars.manage", true);
        friend = server.addPlayer("Friend");
        player.performCommand("potionwars");
        friend.performCommand("potionwars");
        player.performCommand("potionwars start");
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
    void potionsKeepComing() {
        server.getScheduler().performTicks(20 * 60);
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            count += item != null ? item.getAmount() : 0;
        }
        assertTrue(count >= 9, "" + count);
    }

    @Test
    void onlyMagicHurts() {
        assertTrue(game.allowsDamage(player, friend, new EntityDamageEvent(player,
                EntityDamageEvent.DamageCause.MAGIC, 5)));
        assertFalse(game.allowsDamage(player, friend, new EntityDamageEvent(player,
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 5)));
        game.died(friend, null);
        assertTrue(heard(friend).contains("§6Player won Potion Wars!"));
    }
}
