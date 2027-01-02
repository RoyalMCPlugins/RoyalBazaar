package com.mystipixel.royalbazaar.hooks;

import com.mystipixel.royalbazaar.market.TradeSide;
import com.willfp.libreforge.DispatcherKt;
import com.willfp.libreforge.triggers.Trigger;
import com.willfp.libreforge.triggers.TriggerData;
import com.willfp.libreforge.triggers.TriggerParameter;
import com.willfp.libreforge.triggers.Triggers;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Set;

/** libreforge, for eco before 2027.01. */
final class OldTradeTriggers implements TradeTriggers {

    private final TradeTrigger buy = new TradeTrigger("bazaar_buy", LibreforgeTriggers.BUY_DESCRIPTION);
    private final TradeTrigger sell = new TradeTrigger("bazaar_sell", LibreforgeTriggers.SELL_DESCRIPTION);

    OldTradeTriggers() {
        Triggers.INSTANCE.register(buy);
        Triggers.INSTANCE.register(sell);
    }

    @Override
    public void fire(Player player, TradeSide side, String itemId, ItemStack item, long amount, double total) {
        TriggerData data = data(player, itemId, item, amount, total);
        (side == TradeSide.BUY ? buy : sell).dispatch(data.getDispatcher(), data, null, false);
    }

    static TriggerData data(Player player, String itemId, ItemStack item, long amount, double total) {
        return new TriggerData(DispatcherKt.toDispatcher(player), player, null, null, null, player.getLocation(),
                null, null, item, itemId, amount, total);
    }

    private static final class TradeTrigger extends Trigger {

        private final String description;

        TradeTrigger(String id, String description) {
            super(id);
            this.description = description;
        }

        @Override
        public Set<TriggerParameter> getParameters() {
            return Set.of(TriggerParameter.PLAYER, TriggerParameter.LOCATION, TriggerParameter.ITEM,
                    TriggerParameter.TEXT, TriggerParameter.VALUE, TriggerParameter.ALT_VALUE);
        }

        @Override
        public String getDescription() {
            return description;
        }
    }
}
