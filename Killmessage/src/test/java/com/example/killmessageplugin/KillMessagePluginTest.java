package com.example.killmessageplugin;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class KillMessagePluginTest {

    private ServerMock server;
    private KillMessagePlugin plugin;
    private PlayerMock player;
    private PlayerMock killer;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(KillMessagePlugin.class);
        player = server.addPlayer("Player");
        killer = server.addPlayer("Killer");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String die(Player killer) {
        player.setKiller(killer);
        PlayerDeathEvent event = new PlayerDeathEvent(player, new ArrayList<>(), 0, "normal message");
        server.getPluginManager().callEvent(event);
        return event.getDeathMessage();
    }

    @Test
    void theWeaponIsNamed() {
        assertEquals("§ePlayer has been killed by §cKiller§e using §bhand", die(killer));
        killer.getInventory().setItemInMainHand(new ItemStack(Material.STONE_AXE));
        assertEquals("§ePlayer has been killed by §cKiller§e using §bstone axe", die(killer));
        assertEquals("normal message", die(null));
    }

    @Test
    void hiddenPlayersStaySecret() {
        killer.setMetadata("vanished", new FixedMetadataValue(plugin, true));
        assertEquals("§cPlayer died to an unknown reason", die(killer));
    }
}
