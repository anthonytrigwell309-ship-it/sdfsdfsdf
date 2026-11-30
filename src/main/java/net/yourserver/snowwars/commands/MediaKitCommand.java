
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

public class MediaKitCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        PlayerInventory inv = player.getInventory();

        // Netherite armour
        ItemStack helmet = enchanted(Material.NETHERITE_HELMET,
                Enchantment.PROTECTION_ENVIRONMENTAL, 4,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1);

        ItemStack chestplate = enchanted(Material.NETHERITE_CHESTPLATE,
                Enchantment.PROTECTION_ENVIRONMENTAL, 4,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1);

        ItemStack leggings = enchanted(Material.NETHERITE_LEGGINGS,
                Enchantment.PROTECTION_ENVIRONMENTAL, 4,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1);

        ItemStack boots = enchanted(Material.NETHERITE_BOOTS,
                Enchantment.PROTECTION_ENVIRONMENTAL, 4,
                Enchantment.FEATHER_FALLING, 4,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1);

        inv.setHelmet(helmet);
        inv.setChestplate(chestplate);
        inv.setLeggings(leggings);
        inv.setBoots(boots);

        // Totem in offhand
        inv.setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING));

        // Main weapons
        ItemStack sword = enchanted(Material.NETHERITE_SWORD,
                Enchantment.SHARPNESS, 5,
                Enchantment.FIRE_ASPECT, 2,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1);

        ItemStack pickaxe = enchanted(Material.NETHERITE_PICKAXE,
                Enchantment.EFFICIENCY, 5,
                Enchantment.UNBREAKING, 3,
                Enchantment.MENDING, 1);

        // Other PvP supplies
        ItemStack obsidian = new ItemStack(Material.OBSIDIAN, 64);
        ItemStack cobwebs = new ItemStack(Material.COBWEB, 64);
        ItemStack pearls = new ItemStack(Material.ENDER_PEARL, 16);
        ItemStack gaps = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 16);

        // Custom fishing rods
        ItemStack rod1 = enchanted(Material.FISHING_ROD,
                Enchantment.LUCK_OF_THE_SEA, 3,
                Enchantment.LURE, 3,
                Enchantment.UNBREAKING, 3);

        name(rod1, ChatColor.GOLD + "Media Rod");

        ItemStack rod2 = enchanted(Material.FISHING_ROD,
                Enchantment.LUCK_OF_THE_SEA, 3,
                Enchantment.LURE, 3,
                Enchantment.UNBREAKING, 3);

        name(rod2, ChatColor.AQUA + "Creator Rod");

        // Hotbar layout
        inv.setItem(0, sword);
        inv.setItem(1, cobwebs);
        inv.setItem(2, obsidian);
        inv.setItem(3, gaps);
        inv.setItem(4, pearls);
        inv.setItem(5, new ItemStack(Material.COBWEB, 64));
        inv.setItem(6, rod1);
        inv.setItem(7, rod2);
        inv.setItem(8, new ItemStack(Material.TOTEM_OF_UNDYING));

        // Extra inventory supplies
        inv.addItem(pickaxe);

        for (int i = 0; i < 20; i++) {
            inv.addItem(new ItemStack(Material.TOTEM_OF_UNDYING));
        }

        player.sendMessage(ChatColor.GREEN + "You received the " +
                ChatColor.AQUA + "Media PvP Kit" + ChatColor.GREEN + "!");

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
}
