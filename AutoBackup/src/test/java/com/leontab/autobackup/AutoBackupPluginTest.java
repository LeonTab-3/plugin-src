package com.leontab.autobackup;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

class AutoBackupPluginTest {

    private ServerMock server;
    private PlayerMock player;
    private @TempDir Path folder;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        AutoBackupPlugin plugin = MockBukkit.load(AutoBackupPlugin.class);
        player = server.addPlayer("Player");
        player.addAttachment(plugin, "autobackup.use", true);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void theZipHasAllFiles() throws IOException {
        Path world = Files.createDirectories(folder.resolve("world/region")).getParent();
        Files.writeString(world.resolve("level.dat"), "level");
        Files.writeString(world.resolve("region/r.0.0.mca"), "region");
        Files.writeString(world.resolve("session.lock"), "lock");
        Path zip = folder.resolve("2026-01-01.zip");
        AutoBackupPlugin.pack(Map.of("world", world), zip);
        try (ZipFile file = new ZipFile(zip.toFile())) {
            assertEquals(2, file.size());
            assertNotNull(file.getEntry("world/region/r.0.0.mca"));
        }
        assertFalse(Files.exists(folder.resolve("2026-01-01.zip.part")));
    }

    @Test
    void theNewFoldersAreSavedWithThePlayers() throws IOException {
        Path world = Files.createDirectories(folder.resolve("world"));
        Path nether = Files.createDirectories(world.resolve("dimensions/minecraft/the_nether"));
        Path end = Files.createDirectories(world.resolve("dimensions/minecraft/the_end"));
        Files.writeString(world.resolve("level.dat"), "level");
        Files.writeString(nether.resolve("nether.mca"), "nether");
        Files.writeString(end.resolve("end.mca"), "end");
        Map<String, Path> folders = new LinkedHashMap<>();
        AutoBackupPlugin.addFolders(folders, "world_nether", nether);
        Path zip = folder.resolve("2026-01-01.zip");
        AutoBackupPlugin.pack(folders, zip);
        try (ZipFile file = new ZipFile(zip.toFile())) {
            assertEquals(2, file.size());
            assertNotNull(file.getEntry("world/level.dat"));
            assertNotNull(file.getEntry("world/dimensions/minecraft/the_nether/nether.mca"));
        }
    }

    @Test
    void theOldFoldersKeepTheNameOfTheWorld() {
        Map<String, Path> folders = new LinkedHashMap<>();
        AutoBackupPlugin.addFolders(folders, "world_nether", folder.resolve("world_nether"));
        assertEquals(Map.of("world_nether", folder.resolve("world_nether")), folders);
    }

    @Test
    void onlyTheNewestStay() throws IOException {
        for (int day = 1; day <= 5; day++) {
            Files.createFile(folder.resolve("2026-01-0" + day + ".zip"));
        }
        Files.createFile(folder.resolve("important.zip"));
        AutoBackupPlugin.deleteOld(folder, 2);
        assertFalse(Files.exists(folder.resolve("2026-01-03.zip")));
        assertTrue(Files.exists(folder.resolve("2026-01-04.zip")));
        assertTrue(Files.exists(folder.resolve("important.zip")));
    }
}
