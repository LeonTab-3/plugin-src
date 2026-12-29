package org.example.battlepass;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class SpiderKillListenerTest {

    private ServerMock server;
    private PlayerMock player;
    private NamespacedKey killsKey;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        killsKey = new NamespacedKey(MockBukkit.load(SpiderAbilityPlugin.class), "spider_kills");
        player = server.addPlayer("Player");
        player.setGameMode(GameMode.SURVIVAL);
        player.setAllowFlight(false);
        player.getInventory().addItem(new ItemStack(Material.STRING));
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void setKills(int kills) {
        player.getPersistentDataContainer().set(killsKey, PersistentDataType.INTEGER, kills);
    }

    private void kill(EntityType type) {
        LivingEntity mob = (LivingEntity) player.getWorld().spawnEntity(player.getLocation(), type);
        mob.setKiller(player);
        server.getPluginManager().callEvent(new EntityDeathEvent(mob, new ArrayList<>(), 0));
    }

    private boolean mayFly() {
        server.getScheduler().performTicks(10);
        return player.getAllowFlight();
    }

    @Test
    void theLastSpiderUnlocksFlying() {
        setKills(1998);
        kill(EntityType.SPIDER);
        assertFalse(mayFly());
        kill(EntityType.SPIDER);
        assertTrue(mayFly());
    }

    @Test
    void otherMobsDoNotCount() {
        setKills(1999);
        kill(EntityType.ZOMBIE);
        assertFalse(mayFly());
    }

    @Test
    void flyingNeedsString() {
        setKills(2000);
        assertTrue(mayFly());
        player.getInventory().clear();
        assertFalse(mayFly());
    }

    @Test
    void creativePlayersKeepFlying() {
        setKills(2000);
        assertTrue(mayFly());
        player.setGameMode(GameMode.CREATIVE);
        player.setAllowFlight(true);
        player.getInventory().clear();
        assertTrue(mayFly());
    }
}
