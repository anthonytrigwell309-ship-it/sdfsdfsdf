package net.yourserver.snowwars.commands;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class KitsCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(ChatColor.AQUA + "Kits: " + ChatColor.WHITE + "/kits crystal");
            return true;
        }

        if (args[0].equalsIgnoreCase("crystal")) {
            giveCrystalKit(player);
            player.sendMessage(ChatColor.GREEN + "You received the Crystal PvP kit!");
        } else {
            player.sendMessage(ChatColor.RED + "Unknown kit. Try /kits crystal");
        }
        return true;
    }

    private void giveCrystalKit(Player player) {
        player.getInventory().clear();

        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        sword.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, 5);
        sword.addUnsafeEnchantment(Enchantment.KNOCKBACK, 2);

        ItemStack pickaxe = new ItemStack(Material.GOLDEN_PICKAXE, 1);
        pickaxe.addUnsafeEnchantment(Enchantment.DIG_SPEED, 5);

        ItemStack obsidian = new ItemStack(Material.OBSIDIAN, 16);
        ItemStack crystals = new ItemStack(Material.END_CRYSTAL, 16);
        ItemStack gapples = new ItemStack(Material.GOLDEN_APPLE, 6);
        ItemStack totem = new ItemStack(Material.TOTEM_OF_UNDYING, 1);

        ItemStack armor = null;
        for (Material mat : new Material[]{Material.DIAMOND_HELMET, Material.DIAMOND_CHESTPLATE,
                Material.DIAMOND_LEGGINGS, Material.DIAMOND_BOOTS}) {
            ItemStack piece = new ItemStack(mat);
            piece.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, 4);
            player.getInventory().addItem(piece);
        }

        player.getInventory().addItem(sword, pickaxe, obsidian, crystals, gapples, totem);
    }
}
