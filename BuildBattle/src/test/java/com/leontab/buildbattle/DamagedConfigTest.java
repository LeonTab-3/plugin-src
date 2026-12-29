package com.leontab.buildbattle;

import be.seeseemelk.mockbukkit.MockBukkit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class DamagedConfigTest {

    private BuildBattlePlugin plugin;

    @BeforeEach
    void setUp() {
        MockBukkit.mock();
        plugin = MockBukkit.load(BuildBattlePlugin.class);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int keptFiles() {
        return plugin.getDataFolder().list((folder, name) -> name.startsWith("config.yml.broken-")).length;
    }

    @Test
    void savingKeepsADamagedFile() throws IOException {
        Files.writeString(new File(plugin.getDataFolder(), "config.yml").toPath(), "a: [broken");
        plugin.saveConfig();
        assertEquals(1, keptFiles());
        plugin.saveConfig(); // The new file is fine
        assertEquals(1, keptFiles());
    }
}
