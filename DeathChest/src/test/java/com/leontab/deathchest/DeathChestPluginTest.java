package com.leontab.deathchest;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

class DeathChestPluginTest {

    private ServerMock server;
    private DeathChestPlugin plugin;
    private PlayerMock owner;
    private Block block;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(DeathChestPlugin.class);
        owner = server.addPlayer("Owner");
        owner.setLocation(new Location(owner.getWorld(), 10.5, 80, 10.5));
        block = owner.getWorld().getBlockAt(10, 80, 10);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void dieWithDiamonds() {
        owner.getInventory().addItem(new ItemStack(Material.DIAMOND, 7));
        owner.setHealth(0);
    }

    private void rightClick(PlayerMock player) {
        server.getPluginManager().callEvent(new PlayerInteractEvent(
                player, Action.RIGHT_CLICK_BLOCK, null, block, BlockFace.UP, EquipmentSlot.HAND));
    }

    private boolean chestIsOpen(PlayerMock player) {
        return player.getOpenInventory().getTopInventory() != null
                && player.getOpenInventory().getTopInventory().getHolder() instanceof DeathChest;
    }

    @Test
    void ownerFindsTheItemsInTheChest() {
        dieWithDiamonds();
        assertEquals(DeathChestPlugin.CHEST, block.getType());

        rightClick(owner);
        assertTrue(chestIsOpen(owner));
        assertTrue(owner.getOpenInventory().getTopInventory().contains(Material.DIAMOND, 7));
    }

    @Test
    void deathWithoutItemsLeavesNoChest() {
        owner.setHealth(0);
        assertEquals(Material.AIR, block.getType());
    }

    @Test
    void strangerCannotOpenOrBreakAProtectedChest() {
        dieWithDiamonds();
        PlayerMock stranger = server.addPlayer("Stranger");

        rightClick(stranger);
        assertFalse(chestIsOpen(stranger));

        BlockBreakEvent event = new BlockBreakEvent(block, stranger);
        server.getPluginManager().callEvent(event);
        assertTrue(event.isCancelled());
        assertEquals(DeathChestPlugin.CHEST, block.getType());
    }

    @Test
    void emptiedChestDisappears() {
        dieWithDiamonds();
        rightClick(owner);
        owner.getOpenInventory().getTopInventory().clear();
        owner.closeInventory();
        assertEquals(Material.AIR, block.getType());
    }

    @Test
    void chestExpires() {
        dieWithDiamonds();
        plugin.removeExpired(System.currentTimeMillis() + 29 * 60_000);
        assertEquals(DeathChestPlugin.CHEST, block.getType());
        plugin.removeExpired(System.currentTimeMillis() + 31 * 60_000);
        assertEquals(Material.AIR, block.getType());
    }

    @Test
    void chestReplacesLavaButNotStone() {
        block.setType(Material.STONE);
        Block above = block.getRelative(BlockFace.UP);
        above.setType(Material.LAVA);
        dieWithDiamonds();
        assertEquals(Material.STONE, block.getType());
        assertEquals(DeathChestPlugin.CHEST, above.getType());
    }

    @Test
    void aDamagedFileIsKept() throws IOException {
        plugin.getDataFolder().mkdirs();
        Files.writeString(new File(plugin.getDataFolder(), "chests.yml").toPath(), "a: [broken");
        plugin.onEnable();
        String[] kept = plugin.getDataFolder().list((folder, name) -> name.startsWith("chests.yml.broken-"));
        assertEquals(1, kept.length);
    }

    @Test
    void anUnreadableEntryDoesNotDeleteTheOthers() throws IOException {
        plugin.getDataFolder().mkdirs();
        File file = new File(plugin.getDataFolder(), "chests.yml");
        Files.writeString(file.toPath(), "chests:\n  '0':\n    owner: nonsense\n");
        assertThrows(IllegalArgumentException.class, plugin::onEnable);
        plugin.onDisable();
        assertTrue(Files.readString(file.toPath()).contains("nonsense"));
    }
}
