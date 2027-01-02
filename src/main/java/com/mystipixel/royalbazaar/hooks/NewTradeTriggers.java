package com.mystipixel.royalbazaar.hooks;

import com.mystipixel.royalbazaar.market.TradeSide;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import wiki.ecohub.game.entity.EntityExtensions;
import wiki.ecohub.rules.trigger.Trigger;
import wiki.ecohub.rules.trigger.TriggerData;
import wiki.ecohub.rules.trigger.TriggerParameter;
import wiki.ecohub.rules.trigger.Triggers;

import java.util.Set;

/** eco 2027.01 and newer. */
final class NewTradeTriggers implements TradeTriggers {

    private final TradeTrigger buy = new TradeTrigger("bazaar_buy", LibreforgeTriggers.BUY_DESCRIPTION);
    private final TradeTrigger sell = new TradeTrigger("bazaar_sell", LibreforgeTriggers.SELL_DESCRIPTION);

    NewTradeTriggers() {
        Triggers.INSTANCE.register(buy);
        Triggers.INSTANCE.register(sell);
    }

    @Override
    public void fire(Player player, TradeSide side, String itemId, ItemStack item, long amount, double total) {
        TriggerData data = data(player, itemId, item, amount, total);
        (side == TradeSide.BUY ? buy : sell).dispatch(data.getDispatcher(), data, null, false);
    }

    static TriggerData data(Player player, String itemId, ItemStack item, long amount, double total) {
        return new TriggerData(EntityExtensions.toDispatcher(player), player, null, null, null, player.getLocation(),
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
