package com.mystipixel.royalbazaar.hooks;

import com.mystipixel.royalbazaar.market.TradeSide;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** The registered triggers. libreforge moved into eco in 2027.01 under other class names, so there is one for each. */
interface TradeTriggers {

    void fire(Player player, TradeSide side, String itemId, ItemStack item, long amount, double total);

    /** Registers them with what is installed. Throws a LinkageError if that is neither the old nor the new one. */
    static TradeTriggers register() {
        return EcoItems.exists("wiki.ecohub.rules.trigger.Triggers") ? new NewTradeTriggers() : new OldTradeTriggers();
    }
}
