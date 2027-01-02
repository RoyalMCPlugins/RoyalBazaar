package com.mystipixel.royalbazaar.hooks;

import com.willfp.eco.core.items.Items;
import com.willfp.eco.core.items.TestableItem;
import org.bukkit.inventory.ItemStack;

/** eco before 2027.01. */
final class OldEcoItems implements EcoItems {

    @Override
    public boolean isCustom(ItemStack stack) {
        return Items.isCustomItem(stack);
    }

    @Override
    public Item lookup(String id) {
        return new Found(Items.lookup(id));
    }

    private record Found(TestableItem item) implements Item {

        @Override
        public boolean matches(ItemStack stack) {
            return item.matches(stack);
        }

        @Override
        public ItemStack example() {
            return item.getItem();
        }
    }
}
