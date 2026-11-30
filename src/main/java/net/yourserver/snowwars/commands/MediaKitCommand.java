package net.yourserver.snowwars.commands;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class MediaKitCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        ItemStack compass = named(Material.COMPASS, ChatColor.GOLD + "Hub Compass");
        ItemStack nameTag = named(Material.NAME_TAG, ChatColor.AQUA + "Rename Tag");
        ItemStack clock = named(Material.CLOCK, ChatColor.YELLOW + "Server Time");
        ItemStack firework = named(Material.FIREWORK_ROCKET, ChatColor.LIGHT_PURPLE + "Hype Firework");
        ItemStack map = named(Material.FILLED_MAP, ChatColor.GREEN + "World Map");

        player.getInventory().addItem(compass, nameTag, clock, firework, map);
        player.sendMessage(ChatColor.GREEN + "You received the Media Kit — good for clips & streams!");
        return true;
    }

    private ItemStack named(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }
}
