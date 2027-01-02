package com.mystipixel.royalbazaar.hooks;

import org.bukkit.inventory.ItemStack;
import wiki.ecohub.game.item.Items;
import wiki.ecohub.game.item.lookup.TestableItem;

/** eco 2027.01 and newer. */
final class NewEcoItems implements EcoItems {

    @Override
    public boolean isCustom(ItemStack stack) {
        return Items.isCustomItem(stack);
    }

    @Override
    public Item lookup(String id) {
        return new Found(Items.INSTANCE.lookup(id));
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
