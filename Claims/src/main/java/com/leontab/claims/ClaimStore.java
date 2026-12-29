package com.leontab.claims;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Knows who owns which chunk and whom the owners trust. */
class ClaimStore {

    record ChunkKey(UUID world, int x, int z) {

        static ChunkKey of(Location location) {
            return new ChunkKey(location.getWorld().getUID(), location.getBlockX() >> 4, location.getBlockZ() >> 4);
        }

        static ChunkKey parse(String text) {
            String[] parts = text.split(";");
            return new ChunkKey(UUID.fromString(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        }

        @Override
        public String toString() {
            return world + ";" + x + ";" + z;
        }
    }

    private final File file;
    private final Map<ChunkKey, UUID> owners = new HashMap<>();
    // The trusted players of every owner. They are trusted in all chunks of the owner.
    private final Map<UUID, Set<UUID>> trusted = new HashMap<>();

    ClaimStore(File file) {
        this.file = file;
        YamlConfiguration data = read(file);
        ConfigurationSection claims = data.getConfigurationSection("claims");
        if (claims != null) {
            for (String owner : claims.getKeys(false)) {
                for (String chunk : claims.getStringList(owner)) {
                    owners.put(ChunkKey.parse(chunk), UUID.fromString(owner));
                }
            }
        }
        ConfigurationSection trust = data.getConfigurationSection("trusted");
        if (trust != null) {
            for (String owner : trust.getKeys(false)) {
                Set<UUID> players = new HashSet<>();
                trust.getStringList(owner).forEach(id -> players.add(UUID.fromString(id)));
                trusted.put(UUID.fromString(owner), players);
            }
        }
    }

    UUID ownerAt(Location location) {
        return owners.get(ChunkKey.of(location));
    }

    UUID ownerAt(Block block) {
        return owners.get(new ChunkKey(block.getWorld().getUID(), block.getX() >> 4, block.getZ() >> 4));
    }

    long countOf(UUID owner) {
        return owners.values().stream().filter(owner::equals).count();
    }

    boolean isTrusted(UUID owner, UUID player) {
        return owner.equals(player) || trusted.getOrDefault(owner, Set.of()).contains(player);
    }

    void claim(Location location, UUID owner) throws IOException {
        owners.put(ChunkKey.of(location), owner);
        save();
    }

    void unclaim(Location location) throws IOException {
        owners.remove(ChunkKey.of(location));
        save();
    }

    void trust(UUID owner, UUID player) throws IOException {
        trusted.computeIfAbsent(owner, id -> new HashSet<>()).add(player);
        save();
    }

    /** Returns false when the player was not trusted. */
    boolean untrust(UUID owner, UUID player) throws IOException {
        if (!trusted.getOrDefault(owner, Set.of()).contains(player)) {
            return false;
        }
        trusted.get(owner).remove(player);
        save();
        return true;
    }

    private void save() throws IOException {
        Map<UUID, List<String>> chunks = new HashMap<>();
        owners.forEach((chunk, owner) ->
                chunks.computeIfAbsent(owner, id -> new ArrayList<>()).add(chunk.toString()));
        YamlConfiguration data = new YamlConfiguration();
        chunks.forEach((owner, list) -> data.set("claims." + owner, list));
        trusted.forEach((owner, players) ->
                data.set("trusted." + owner, players.stream().map(UUID::toString).toList()));
        data.save(file);
    }

    /** A damaged file is kept under another name, because the next save would overwrite it. */
    private static YamlConfiguration read(File file) {
        YamlConfiguration data = new YamlConfiguration();
        if (!file.exists()) {
            return data;
        }
        try {
            data.load(file);
        } catch (IOException e) {
            // The file may be fine, so nothing may overwrite it. This stops the plugin.
            throw new IllegalStateException("Could not read " + file, e);
        } catch (InvalidConfigurationException e) {
            File copy = new File(file.getPath() + ".broken-" + System.currentTimeMillis());
            if (!file.renameTo(copy)) {
                throw new IllegalStateException("Could not read " + file + " and not rename it", e);
            }
            Logger.getLogger("Claims").log(Level.SEVERE, "Could not read " + file + ". It is kept as " + copy.getName() + ".", e);
        }
        return data;
    }
}
