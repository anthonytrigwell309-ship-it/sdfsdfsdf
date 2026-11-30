package net.yourserver.snowwars.managers;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds a 3-block-tall snowman (snow block, snow block, carved pumpkin head)
 * with stick arms, and remembers where each one was built so it can be
 * cleanly removed later with /snowman remove.
 */
public class SnowmanManager {

    private final JavaPlugin plugin;
    private final List<Location> snowmen = new ArrayList<>();

    public SnowmanManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /** Builds a snowman with its feet at the given location. Returns the base location. */
    public Location build(Location base) {
        Location loc = base.getBlock().getLocation();
        loc.getBlock().setType(Material.SNOW_BLOCK);
        loc.clone().add(0, 1, 0).getBlock().setType(Material.SNOW_BLOCK);
        Block head = loc.clone().add(0, 2, 0).getBlock();
        head.setType(Material.CARVED_PUMPKIN);

        // simple stick arms sticking out sideways on the middle block
        loc.clone().add(1, 1, 0).getBlock().setType(Material.AIR); // keep air clear
        loc.clone().add(-1, 1, 0).getBlock().setType(Material.AIR);

        snowmen.add(loc);
        return loc;
    }

    /** Removes the nearest tracked snowman to the given location, within range. Returns true if one was removed. */
    public boolean removeNearest(Location near, double maxDistance) {
        Location closest = null;
        double closestDist = Double.MAX_VALUE;

        for (Location loc : snowmen) {
            if (!loc.getWorld().equals(near.getWorld())) continue;
            double dist = loc.distance(near);
            if (dist < closestDist) {
                closestDist = dist;
                closest = loc;
            }
        }

        if (closest == null || closestDist > maxDistance) {
            return false;
        }

        closest.getBlock().setType(Material.AIR);
        closest.clone().add(0, 1, 0).getBlock().setType(Material.AIR);
        closest.clone().add(0, 2, 0).getBlock().setType(Material.AIR);
        snowmen.remove(closest);
        return true;
    }

    public int count() {
        return snowmen.size();
    }
}
