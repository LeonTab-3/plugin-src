package org.example.gemplugin;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class GemPluginTest {

    private ServerMock server;
    private GemPlugin plugin;
    private PlayerMock alice;
    private PlayerMock bob;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GemPlugin.class);
        alice = server.addPlayer("Alice");
        bob = server.addPlayer("Bob");
        alice.addAttachment(plugin, "gemplugin.gem", true);
        alice.performCommand("gem blade");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int level() {
        return plugin.getConfig().getInt("gems." + alice.getUniqueId() + ".level");
    }

    @Test
    void killsUpgradeTheGem() {
        assertEquals(1, level());
        bob.setKiller(alice);
        bob.setHealth(0);
        assertEquals(2, level());
    }

    @Test
    void aDamagedFileIsKept() throws IOException {
        File file = new File(plugin.getDataFolder(), "config.yml");
        server.getPluginManager().disablePlugin(plugin);
        Files.writeString(file.toPath(), "gems: [broken");
        server.getPluginManager().enablePlugin(plugin);
        File[] copies = plugin.getDataFolder().listFiles((folder, name) -> name.startsWith("config.yml.broken-"));
        assertEquals(1, copies.length);
        assertEquals("gems: [broken", Files.readString(copies[0].toPath()));
    }
}
