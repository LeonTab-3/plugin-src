package com.leontab.skills;

import be.seeseemelk.mockbukkit.MockBukkit;
import be.seeseemelk.mockbukkit.ServerMock;
import be.seeseemelk.mockbukkit.entity.LivingEntityMock;
import be.seeseemelk.mockbukkit.entity.PlayerMock;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkillsPluginTest {

    private ServerMock server;
    private SkillsPlugin plugin;
    private PlayerMock player;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = MockBukkit.load(SkillsPlugin.class);
        player = server.addPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int mine(Material ore, Material drop) {
        Block block = player.getWorld().getBlockAt(0, 50, 0);
        block.setType(ore);
        Item item = player.getWorld().dropItem(block.getLocation(), new ItemStack(drop));
        server.getPluginManager().callEvent(
                new BlockDropItemEvent(block, block.getState(), player, new ArrayList<>(List.of(item))));
        return item.getItemStack().getAmount();
    }

    private LivingEntityMock spawnZombie() {
        return (LivingEntityMock) player.getWorld().spawnEntity(player.getLocation(), EntityType.ZOMBIE);
    }

    @Test
    void levelsNeedMoreAndMorePoints() {
        assertEquals(0, Skill.levelFor(49));
        for (int level = 1; level <= 50; level++) {
            assertEquals(level, Skill.levelFor(Skill.pointsFor(level)));
            assertEquals(level - 1, Skill.levelFor(Skill.pointsFor(level) - 1));
        }
    }

    @Test
    void miningOresGivesPoints() {
        for (int i = 0; i < 10; i++) {
            mine(Material.DIAMOND_ORE, Material.DIAMOND);
        }
        assertEquals(1, plugin.levelOf(player, Skill.MINING));
        assertEquals(0, plugin.levelOf(player, Skill.FARMING));
    }

    @Test
    void silkTouchGivesNothing() {
        assertEquals(1, mine(Material.DIAMOND_ORE, Material.DIAMOND_ORE));
        assertEquals(0, plugin.pointsOf(player, Skill.MINING));
        mine(Material.STONE, Material.COBBLESTONE);
        assertEquals(0, plugin.pointsOf(player, Skill.MINING));
    }

    @Test
    void highLevelsSometimesDoubleTheOre() {
        plugin.addPoints(player, Skill.MINING, 1_000_000);
        assertEquals(50, plugin.levelOf(player, Skill.MINING));
        int total = 0;
        for (int i = 0; i < 1000; i++) {
            total += mine(Material.DIAMOND_ORE, Material.DIAMOND);
        }
        assertTrue(total > 1350 && total < 1650, "Expected about 1500 diamonds, got " + total);
    }

    @Test
    void fightersDealMoreDamageToMonsters() {
        plugin.addPoints(player, Skill.FIGHTING, 1_000_000);
        EntityDamageByEntityEvent hit = new EntityDamageByEntityEvent(player, spawnZombie(),
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 8);
        server.getPluginManager().callEvent(hit);
        assertEquals(10, hit.getDamage(), 0.001);

        EntityDamageByEntityEvent fight = new EntityDamageByEntityEvent(player, server.addPlayer(),
                EntityDamageEvent.DamageCause.ENTITY_ATTACK, 8);
        server.getPluginManager().callEvent(fight);
        assertEquals(8, fight.getDamage(), 0.001);
    }

    @Test
    void killsGivePoints() {
        LivingEntityMock zombie = spawnZombie();
        zombie.setKiller(player);
        server.getPluginManager().callEvent(new EntityDeathEvent(zombie, new ArrayList<>(), 0));
        assertEquals(10, plugin.pointsOf(player, Skill.FIGHTING));
    }
}
