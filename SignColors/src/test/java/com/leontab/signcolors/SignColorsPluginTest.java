package com.leontab.signcolors;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.block.SignChangeEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SignColorsPluginTest {

    private ServerMock server;
    private SignColorsPlugin plugin;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SignColorsPlugin.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private String[] write(PlayerMock player, String... lines) {
        Block block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(Material.OAK_SIGN);
        SignChangeEvent event = new SignChangeEvent(block, player, lines);
        server.getPluginManager().callEvent(event);
        return event.getLines();
    }

    @Test
    void codesBecomeColors() {
        PlayerMock player = server.addPlayer("Player");
        player.addAttachment(plugin, "signcolors.use", true);
        assertArrayEquals(new String[]{"§6Shop", "§lBread & Butter", "", "Normal"},
                write(player, "&6Shop", "&lBread & Butter", "", "Normal"));
    }

    @Test
    void hexColorsWork() {
        assertEquals("§x§f§f§a§a§0§0Hi", SignColorsPlugin.color("&#ffaa00Hi"));
        assertEquals("&#ffHi", SignColorsPlugin.color("&#ffHi"));
    }

    @Test
    void thePermissionIsNeeded() {
        PlayerMock player = server.addPlayer("Player");
        player.addAttachment(plugin, "signcolors.use", false);
        assertEquals("&6Shop", write(player, "&6Shop", "", "", "")[0]);
    }
}
