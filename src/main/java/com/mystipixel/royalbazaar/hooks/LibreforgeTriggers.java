package com.mystipixel.royalbazaar.hooks;

import com.mystipixel.royalbazaar.market.TradeSide;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The libreforge triggers {@code bazaar_buy} and {@code bazaar_sell}, for EcoQuests, EcoSkills, EcoBattlepass and
 * the rest. {@code text} is the listing id, {@code value} the amount traded, {@code alt_value} the coins and
 * {@code item} the item. Does nothing without libreforge, which older eco plugins load while the server starts, so
 * it is waited for. Since 2027.01 it is a part of eco itself, which Bukkit still finds under the old name.
 */
public final class LibreforgeTriggers implements Listener {

    public static final String LIBREFORGE = "libreforge";

    static final String BUY_DESCRIPTION = "Fires when a player buys from the Bazaar.";
    static final String SELL_DESCRIPTION = "Fires when a player sells to the Bazaar.";

    private final Logger logger;
    // null until registered
    private TradeTriggers registered;
    private boolean failed;
    private String version;

    public LibreforgeTriggers(Logger logger) {
        this.logger = logger;
    }

    public void registerIfEnabled(Plugin libreforge) {
        if (registered != null || failed || libreforge == null || !libreforge.isEnabled()) {
            return;
        }
        version = libreforge.getName() + " " + libreforge.getPluginMeta().getVersion();
        try {
            registered = TradeTriggers.register();
            logger.info(version + " detected: triggers bazaar_buy and bazaar_sell enabled.");
        } catch (RuntimeException | LinkageError e) {
            failed = true;
            logger.log(Level.WARNING, "Could not add the bazaar_buy and bazaar_sell triggers to " + version
                    + ". Trading is not affected.", e);
        }
    }

    @EventHandler
    public void onPluginEnable(PluginEnableEvent event) {
        String name = event.getPlugin().getName();
        if (name.equals(LIBREFORGE) || name.equals("eco")) {
            registerIfEnabled(Bukkit.getPluginManager().getPlugin(LIBREFORGE));
        }
    }

    public void fire(Player player, TradeSide side, String itemId, ItemStack item, long amount, double total) {
        if (registered == null || failed || !player.isOnline()) {
            return;
        }
        try {
            registered.fire(player, side, itemId, item, amount, total);
        } catch (LinkageError e) {
            failed = true;
            logger.log(Level.WARNING, "The bazaar_buy and bazaar_sell triggers don't work with " + version
                    + ". Trading is not affected.", e);
        }
    }
}
