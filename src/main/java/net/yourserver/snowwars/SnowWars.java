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
        this.snowmanManager = new SnowmanManager(this);
        this.eventManager = new EventManager(this);

        // Commands
        getCommand("snowman").setExecutor(new SnowmanCommand(snowmanManager));
        getCommand("kits").setExecutor(new KitsCommand());
        getCommand("mediakit").setExecutor(new MediaKitCommand());
        getCommand("gameevent").setExecutor(new GameEventCommand(eventManager));
        getCommand("eventjoin").setExecutor(new EventJoinCommand(eventManager));

        // Listeners (shovel digging, infinite knockback-2 snowballs, event-join clicks)
        getServer().getPluginManager().registerEvents(new SnowGameListener(eventManager), this);

        getLogger().info("SnowWars enabled - run on a Flat world for the snow minigame.");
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
