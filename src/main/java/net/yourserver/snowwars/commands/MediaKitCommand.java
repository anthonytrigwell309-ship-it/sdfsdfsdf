
package net.yourserver.snowwars.commands;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class MediaKitCommand implements CommandExecutor {

    private final JavaPlugin plugin;
    private static final long COOLDOWN = 12 * 60 * 60 * 1000L;

    public MediaKitCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        UUID uuid = player.getUniqueId();
        String path = "mediakit." + uuid;

        long lastClaim = plugin.getConfig().getLong(path, 0L);
        long remaining = COOLDOWN - (System.currentTimeMillis() - lastClaim);

        if (remaining > 0) {
            long hours = remaining / 3600000;
            long minutes = (remaining % 3600000) / 60000;
            long seconds = (remaining % 60000) / 1000;

            player.sendMessage(ChatColor.RED +
                    "You can claim your Media Kit again in "
                    + hours + "h " + minutes + "m " + seconds + "s.");
            return true;
        }

        PlayerInventory inv = player.getInventory();

        // MAXED NETHERITE ARMOUR
        inv.setHelmet(enchanted(Material.NETHERITE_HELMET,
                Enchantment.PROTECTION_ENVIRONMENTAL, 4,
                Enchantment.OXYGEN, 3,
                Enchantment.WATER_WORKER, 1,
                Enchantment.THORNS, 3,
                Enchantment.DURABILITY, 3,
                Enchantment.MENDING, 1));

        inv.setChestplate(enchanted(Material.NETHERITE_CHESTPLATE,
                Enchantment.PROTECTION_ENVIRONMENTAL, 4,
                Enchantment.THORNS, 3,
                Enchantment.DURABILITY, 3,
                Enchantment.MENDING, 1));

        inv.setLeggings(enchanted(Material.NETHERITE_LEGGINGS,
                Enchantment.PROTECTION_ENVIRONMENTAL, 4,
                Enchantment.SWIFT_SNEAK, 3,
                Enchantment.THORNS, 3,
                Enchantment.DURABILITY, 3,
                Enchantment.MENDING, 1));

        inv.setBoots(enchanted(Material.NETHERITE_BOOTS,
                Enchantment.PROTECTION_ENVIRONMENTAL, 4,
                Enchantment.PROTECTION_FALL, 4,
                Enchantment.DEPTH_STRIDER, 3,
                Enchantment.SOUL_SPEED, 3,
                Enchantment.THORNS, 3,
                Enchantment.DURABILITY, 3,
                Enchantment.MENDING, 1));

        inv.setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING));

        // MAXED NETHERITE SWORD
        ItemStack sword = enchanted(Material.NETHERITE_SWORD,
                Enchantment.DAMAGE_ALL, 5,
                Enchantment.FIRE_ASPECT, 2,
                Enchantment.KNOCKBACK, 2,
                Enchantment.LOOT_BONUS_MOBS, 3,
                Enchantment.SWEEPING_EDGE, 3,
                Enchantment.DURABILITY, 3,
                Enchantment.MENDING, 1);

        // MAXED NETHERITE PICKAXE
        ItemStack pickaxe = enchanted(Material.NETHERITE_PICKAXE,
                Enchantment.DIG_SPEED, 5,
                Enchantment.LOOT_BONUS_BLOCKS, 3,
                Enchantment.DURABILITY, 3,
                Enchantment.MENDING, 1);

        // PVP SUPPLIES
        ItemStack cobwebs = new ItemStack(Material.COBWEB, 64);
        ItemStack obsidian = new ItemStack(Material.OBSIDIAN, 64);
        ItemStack pearls = new ItemStack(Material.ENDER_PEARL, 16);
        ItemStack apples = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 16);

        // ENCHANTED FISHING RODS
        ItemStack rod1 = enchanted(Material.FISHING_ROD,
                Enchantment.LUCK, 3,
                Enchantment.LURE, 3,
                Enchantment.DURABILITY, 3,
                Enchantment.MENDING, 1);

        name(rod1, ChatColor.GOLD + "Media Rod");

        ItemStack rod2 = enchanted(Material.FISHING_ROD,
                Enchantment.LUCK, 3,
                Enchantment.LURE, 3,
                Enchantment.DURABILITY, 3,
                Enchantment.MENDING, 1);

        name(rod2, ChatColor.AQUA + "Creator Rod");

        // HOTBAR
        inv.setItem(0, sword);
        inv.setItem(1, cobwebs);
        inv.setItem(2, obsidian);
        inv.setItem(3, apples);
        inv.setItem(4, pearls);
        inv.setItem(5, new ItemStack(Material.COBWEB, 64));
        inv.setItem(6, rod1);
        inv.setItem(7, rod2);
        inv.setItem(8, new ItemStack(Material.TOTEM_OF_UNDYING));

        // EXTRA ITEMS
        give(player, pickaxe);

        for (int i = 0; i < 20; i++) {
            give(player, new ItemStack(Material.TOTEM_OF_UNDYING));
        }

        // SAVE COOLDOWN AFTER SUCCESSFUL CLAIM
        plugin.getConfig().set(path, System.currentTimeMillis());
        plugin.saveConfig();

        player.sendMessage(ChatColor.GREEN + "You received the "
                + ChatColor.AQUA + "MAXED MEDIA KIT" + ChatColor.GREEN + "!");

        player.sendMessage(ChatColor.GRAY +
                "You can claim it again in 12 hours.");

        return true;
    }

    private ItemStack enchanted(Material material, Object... enchantments) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        for (int i = 0; i < enchantments.length; i += 2) {
            Enchantment enchantment = (Enchantment) enchantments[i];
            int level = (int) enchantments[i + 1];
            meta.addEnchant(enchantment, level, true);
        }

        item.setItemMeta(meta);
        return item;
    }

    private void name(ItemStack item, String displayName) {
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(displayName);
        item.setItemMeta(meta);
    }

    private void give(Player player, ItemStack item) {
        player.getInventory().addItem(item).values().forEach(
                leftover -> player.getWorld().dropItemNaturally(
                        player.getLocation(), leftover)
        );
    }
}
