package com.leontab.extrarecipes;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExtraRecipesPlugin extends JavaPlugin implements Listener {

    private static final int CRAFTING_SLOTS = 9;

    private final Map<NamespacedKey, String> descriptions = new LinkedHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        for (Map<?, ?> entry : getConfig().getMapList("recipes")) {
            try {
                addRecipe(entry);
            } catch (IllegalArgumentException e) {
                getLogger().warning("Skipped the recipe " + entry + " in the config.yml: " + e.getMessage());
            }
        }
        getServer().getPluginManager().registerEvents(this, this);
    }

    // Otherwise a /reload would try to add the recipes a second time
    @Override
    public void onDisable() {
        descriptions.keySet().forEach(key -> getServer().removeRecipe(key));
        descriptions.clear();
    }

    private void addRecipe(Map<?, ?> entry) {
        ItemStack result = parse(entry.get("result"));
        if (!(entry.get("from") instanceof List<?> lines)) {
            throw new IllegalArgumentException("\"from\" is missing");
        }
        List<ItemStack> ingredients = new ArrayList<>();
        lines.forEach(line -> ingredients.add(parse(line)));
        int total = ingredients.stream().mapToInt(ItemStack::getAmount).sum();
        if (total < 1 || total > CRAFTING_SLOTS) {
            throw new IllegalArgumentException("a recipe needs 1 to " + CRAFTING_SLOTS + " items");
        }
        // Two recipes may have the same result
        String name = nameOf(result).replace(' ', '_');
        NamespacedKey key = new NamespacedKey(this, name);
        for (int i = 2; descriptions.containsKey(key); i++) {
            key = new NamespacedKey(this, name + "_" + i);
        }
        ShapelessRecipe recipe = new ShapelessRecipe(key, result);
        ingredients.forEach(item -> recipe.addIngredient(item.getAmount(), item.getType()));
        getServer().addRecipe(recipe);
        descriptions.put(key, ChatColor.YELLOW + describe(result) + ChatColor.GRAY + " = "
                + String.join(" + ", ingredients.stream().map(ExtraRecipesPlugin::describe).toList()));
    }

    private static ItemStack parse(Object line) {
        String[] parts = String.valueOf(line).trim().split("\\s+");
        Material material = Material.matchMaterial(parts[0]);
        if (material == null || !material.isItem() || material.isAir()) {
            throw new IllegalArgumentException("there is no item " + parts[0]);
        }
        try {
            int amount = parts.length == 1 ? 1 : Integer.parseInt(parts[1]);
            if (amount >= 1 && amount <= material.getMaxStackSize()) {
                return new ItemStack(material, amount);
            }
        } catch (NumberFormatException e) {
            // Handled below
        }
        throw new IllegalArgumentException("wrong amount in \"" + line + "\"");
    }

    private static String nameOf(ItemStack item) {
        return item.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private static String describe(ItemStack item) {
        return item.getAmount() + "x " + nameOf(item);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        sender.sendMessage(ChatColor.GOLD + (descriptions.isEmpty() ? "There are no extra recipes." : "Extra recipes:"));
        descriptions.values().forEach(sender::sendMessage);
        return true;
    }

    // Shows the recipes in the recipe book
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        event.getPlayer().discoverRecipes(descriptions.keySet());
    }
}
