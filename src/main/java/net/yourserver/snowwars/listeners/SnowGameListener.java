
package net.yourserver.snowwars.listeners;

import net.yourserver.snowwars.managers.EventManager;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Snow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class SnowGameListener implements Listener {

    private static final double KNOCKBACK_MULTIPLIER = 2.6;

    private final EventManager eventManager;

    public SnowGameListener(EventManager eventManager) {
        this.eventManager = eventManager;
    }

    @EventHandler
    public void onSnowDig(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (block.getType() != Material.SNOW) return;

        ItemStack tool = event.getPlayer()
                .getInventory()
                .getItemInMainHand();

        if (!isShovel(tool.getType())) return;

        Snow snow = (Snow) block.getBlockData();
        int layers = snow.getLayers();

        if (layers > snow.getMinimumLayers()) {
            event.setCancelled(true);
            snow.setLayers(layers - 1);
            block.setBlockData(snow);
        }
    }

    private boolean isShovel(Material material) {
        return switch (material) {
            case WOODEN_SHOVEL,
                 STONE_SHOVEL,
                 IRON_SHOVEL,
                 GOLDEN_SHOVEL,
                 DIAMOND_SHOVEL,
                 NETHERITE_SHOVEL -> true;

            default -> false;
        };
    }

    @EventHandler
    public void onSnowballThrow(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Snowball snowball)) return;
        if (!(snowball.getShooter() instanceof Player player)) return;

        ItemStack refill = new ItemStack(Material.SNOWBALL, 1);
        player.getInventory().addItem(refill);
    }

    @EventHandler
    public void onSnowballHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball snowball)) return;
        if (!(event.getHitEntity() instanceof LivingEntity target)) return;
        if (!(snowball.getShooter() instanceof Player shooter)) return;

        Vector direction = target.getLocation().toVector()
                .subtract(shooter.getLocation().toVector())
                .normalize();

        direction.setY(Math.max(direction.getY(), 0.35));

        target.setVelocity(direction.multiply(KNOCKBACK_MULTIPLIER));
    }
}
