package org.example.gem;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GemPluginTest {

    private ServerMock server;
    private GemPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(GemPlugin.class);
        player = server.addPlayer("Player");
        for (String permission : List.of("gemplugin.gem", "gemplugin.usegem")) {
            player.addAttachment(plugin, permission, true);
        }
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void setGem(String name, int level) {
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "gem_name"), PersistentDataType.STRING, name);
        player.getPersistentDataContainer().set(new NamespacedKey(plugin, "gem_level"), PersistentDataType.INTEGER,
                level);
    }

    @Test
    void theGemCannotBeChanged() {
        GemListener gems = new GemListener(plugin);
        player.performCommand("gem lava");
        assertEquals("Lava Gem", gems.getGem(player).getName());
        player.performCommand("gem wind");
        assertEquals("Lava Gem", gems.getGem(player).getName());
    }

    @Test
    void spectatorModeEnds() {
        setGem("Wind Gem", 3);
        player.performCommand("usegem");
        assertEquals(GameMode.SPECTATOR, player.getGameMode());
        server.getScheduler().performTicks(20 * 20);
        assertEquals(GameMode.SURVIVAL, player.getGameMode());
    }

    @Test
    void spectatorModeEndsAfterACrash() {
        PlayerMock crashed = new PlayerMock(server, "Crashed");
        crashed.setGameMode(GameMode.SPECTATOR);
        crashed.getPersistentDataContainer().set(new NamespacedKey(plugin, "mode_before_spectator"),
                PersistentDataType.STRING, "SURVIVAL");
        server.addPlayer(crashed);
        assertEquals(GameMode.SURVIVAL, crashed.getGameMode());
    }

    @Test
    void summonedSkeletonsDropNothing() {
        WitherSkeleton wild = player.getWorld().spawn(player.getLocation(), WitherSkeleton.class);
        assertEquals(1, dropsOf(wild));
        GemAbilities abilities = new GemAbilities(plugin);
        server.getPluginManager().registerEvents(abilities, plugin);
        // The target would come from getTargetEntity, which MockBukkit does not have
        abilities.addMinion(wild, player);
        assertEquals(0, dropsOf(wild));
    }

    private int dropsOf(WitherSkeleton skeleton) {
        EntityDeathEvent event = new EntityDeathEvent(skeleton,
                new ArrayList<>(List.of(new ItemStack(Material.WITHER_SKELETON_SKULL))), 5);
        server.getPluginManager().callEvent(event);
        return event.getDrops().size();
    }

    @Test
    void summonedSkeletonsLeaveItemsOnTheGround() {
        WitherSkeleton skeleton = player.getWorld().spawn(player.getLocation(), WitherSkeleton.class);
        GemAbilities abilities = new GemAbilities(plugin);
        server.getPluginManager().registerEvents(abilities, plugin);
        abilities.addMinion(skeleton, player);
        Item sword = player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.DIAMOND_SWORD));
        EntityPickupItemEvent event = new EntityPickupItemEvent(skeleton, sword, 0);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
    }
}
