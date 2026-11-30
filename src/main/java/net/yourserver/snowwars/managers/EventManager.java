
package net.yourserver.snowwars.managers;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowman;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;

public class EventManager {

    public enum GameEvent {
        CHAOS,
        METEOR_SHOWER,
        FREEZE_TAG,
        LOW_GRAVITY,
        INVISIBLE_RUSH,
        GIANT_STRENGTH,
        BLINDNESS_CHAOS,
        BOUNCE_HOUSE,
        FIRE_FLOOR,
        FIREWORK_BARRAGE,
        RANDOM_TELEPORT,
        SNOW_GOLEM_SQUAD
    }

    private static final PotionEffectType[] MANAGED_EFFECTS = {
            PotionEffectType.SPEED,
            PotionEffectType.JUMP,
            PotionEffectType.SLOW,
            PotionEffectType.SLOW_DIGGING,
            PotionEffectType.SLOW_FALLING,
            PotionEffectType.INVISIBILITY,
            PotionEffectType.INCREASE_DAMAGE,
            PotionEffectType.BLINDNESS,
            PotionEffectType.FIRE_RESISTANCE
    };

    private final JavaPlugin plugin;
    private final Set<Player> participants = new HashSet<>();
    private GameEvent activeEvent;
    private BukkitTask tickTask;
    private int ticks;

    public EventManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public GameEvent getActiveEvent() {
        return activeEvent;
    }

    public boolean isParticipant(Player player) {
        return participants.contains(player);
    }

    public boolean startEvent(GameEvent event) {
        if (activeEvent != null) return false;

        activeEvent = event;
        participants.clear();
        ticks = 0;

        broadcastJoinPrompt(event);

        tickTask = new BukkitRunnable() {
            @Override
            public void run() {
                ticks++;
                tickEvent();
            }
        }.runTaskTimer(plugin, 0L, 20L);

        return true;
    }

    public boolean stopEvent(GameEvent event) {
        if (activeEvent != event) return false;

        if (tickTask != null) {
            tickTask.cancel();
            tickTask = null;
        }

        for (Player player : participants) {
            for (PotionEffectType type : MANAGED_EFFECTS) {
                player.removePotionEffect(type);
            }
            player.setFireTicks(0);
        }

        Bukkit.broadcastMessage(
                ChatColor.RED + "The " + ChatColor.BOLD + event.name()
                        + ChatColor.RESET + ChatColor.RED + " event has ended!"
        );

        participants.clear();
        activeEvent = null;

        return true;
    }

    public boolean join(Player player) {
        if (activeEvent == null) return false;

        if (participants.add(player)) {
            player.sendMessage(
                    ChatColor.GREEN + "You joined the " + activeEvent.name() + " event!"
            );

            applyJoinEffect(player);
            return true;
        }

        return false;
    }

    private void applyJoinEffect(Player player) {
        switch (activeEvent) {
            case CHAOS -> {
                give(player, PotionEffectType.SPEED, 1);
                give(player, PotionEffectType.JUMP, 1);
            }

            case FREEZE_TAG ->
                    give(player, PotionEffectType.SLOW, 0);

            case LOW_GRAVITY -> {
                give(player, PotionEffectType.SLOW_FALLING, 0);
                give(player, PotionEffectType.JUMP, 3);
            }

            case INVISIBLE_RUSH -> {
                give(player, PotionEffectType.INVISIBILITY, 0);
                give(player, PotionEffectType.SPEED, 1);
            }

            case GIANT_STRENGTH -> {
                give(player, PotionEffectType.INCREASE_DAMAGE, 2);
                give(player, PotionEffectType.SLOW, 0);
            }

            case BLINDNESS_CHAOS -> {
                give(player, PotionEffectType.BLINDNESS, 0);
                give(player, PotionEffectType.SPEED, 0);
            }

            case BOUNCE_HOUSE -> {
                give(player, PotionEffectType.JUMP, 4);
                give(player, PotionEffectType.SLOW_FALLING, 0);
            }

            case FIRE_FLOOR ->
                    give(player, PotionEffectType.FIRE_RESISTANCE, 0);

            case SNOW_GOLEM_SQUAD ->
                    spawnAllyGolem(player);

            case METEOR_SHOWER, FIREWORK_BARRAGE, RANDOM_TELEPORT -> {
                // These events use tick-based effects.
            }
        }
    }

    private void give(Player player, PotionEffectType type, int amplifier) {
        player.addPotionEffect(
                new PotionEffect(type, 999999, amplifier, false, false)
        );
    }

    private void spawnAllyGolem(Player player) {
        Location spawnAt = player.getLocation().add(1, 0, 1);

        Snowman golem = player.getWorld().spawn(spawnAt, Snowman.class);

        golem.setCustomName(ChatColor.AQUA + player.getName() + "'s Golem");
        golem.setCustomNameVisible(true);
    }

    private void tickEvent() {
        if (activeEvent == null) return;

        switch (activeEvent) {
            case METEOR_SHOWER -> {
                for (Player player : participants) {
                    Location loc = player.getLocation().add(
                            jitter(5), 0, jitter(5)
                    );

                    loc.getWorld().strikeLightningEffect(loc);
                }
            }

            case FIRE_FLOOR -> {
                for (Player player : participants) {
                    player.setFireTicks(60);
                }
            }

            case FIREWORK_BARRAGE -> {
                for (Player player : participants) {
                    Location loc = player.getLocation().add(
                            jitter(2), 3, jitter(2)
                    );

                    loc.getWorld().spawn(
                            loc,
                            org.bukkit.entity.Firework.class
                    );
                }
            }

            case RANDOM_TELEPORT -> {
                if (ticks % 5 == 0) {
                    for (Player player : participants) {
                        Location dest = player.getLocation().add(
                                jitter(10), 0, jitter(10)
                        );

                        Location highest = dest.getWorld()
                                .getHighestBlockAt(dest)
                                .getLocation()
                                .add(0, 1, 0);

                        player.teleport(highest);
                    }
                }
            }

            default -> {
                // Potion-based events need no per-tick work.
            }
        }
    }

    private double jitter(double range) {
        return (Math.random() * range * 2) - range;
    }

    private void broadcastJoinPrompt(GameEvent event) {
        Bukkit.broadcastMessage(
                ChatColor.GOLD + "" + ChatColor.BOLD
                        + "EVENT STARTED: " + event.name()
        );

        TextComponent message = new TextComponent(
                ChatColor.YELLOW + "Click here to join, or type /eventjoin "
        );

        TextComponent link = new TextComponent(
                ChatColor.GREEN + "" + ChatColor.BOLD + "[CLICK TO JOIN]"
        );

        link.setClickEvent(
                new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/eventjoin")
        );

        message.addExtra(link);

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.spigot().sendMessage(message);
        }
    }
}
