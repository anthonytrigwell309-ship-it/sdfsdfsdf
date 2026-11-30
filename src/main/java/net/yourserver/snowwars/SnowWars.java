
package net.yourserver.snowwars;

import net.yourserver.snowwars.commands.*;
import net.yourserver.snowwars.listeners.SnowGameListener;
import net.yourserver.snowwars.managers.EventManager;
import net.yourserver.snowwars.managers.SnowmanManager;
import org.bukkit.plugin.java.JavaPlugin;

public class SnowWars extends JavaPlugin {

    private SnowmanManager snowmanManager;
    private EventManager eventManager;

    @Override
    public void onEnable() {

        // Create config.yml for saving Media Kit cooldowns
        saveDefaultConfig();

        // Managers
        this.snowmanManager = new SnowmanManager(this);
        this.eventManager = new EventManager(this);

        // Commands
        getCommand("snowman").setExecutor(
                new SnowmanCommand(snowmanManager));

        getCommand("kits").setExecutor(
                new KitsCommand());

        // Media Kit with 12-hour cooldown
        getCommand("mediakit").setExecutor(
                new MediaKitCommand(this));

        getCommand("gameevent").setExecutor(
                new GameEventCommand(eventManager));

        getCommand("eventjoin").setExecutor(
                new EventJoinCommand(eventManager));

        // Listeners
        getServer().getPluginManager().registerEvents(
                new SnowGameListener(eventManager), this);

        getLogger().info("SnowWars enabled successfully!");
        getLogger().info("Media Kit cooldown: 12 hours.");
    }

    @Override
    public void onDisable() {
        getLogger().info("SnowWars disabled.");
    }

    public SnowmanManager getSnowmanManager() {
        return snowmanManager;
    }

    public EventManager getEventManager() {
        return eventManager;
    }
}
