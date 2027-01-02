package com.mystipixel.royalbazaar.hooks;

import org.bukkit.inventory.ItemStack;

/** What the Bazaar asks eco. eco renamed all its classes in 2027.01, so there is one of these for each side. */
interface EcoItems {

    /** Whether an eco plugin made this item, whatever its material is. */
    boolean isCustom(ItemStack stack);

    /** The item for an eco lookup id. Nothing matches an unknown id, and its example is air. */
    Item lookup(String id);

    interface Item {

        boolean matches(ItemStack stack);

        ItemStack example();
    }

    /** The one for the eco that is installed, or null if its classes are neither the old nor the new ones. */
    static EcoItems pick() {
        if (exists("wiki.ecohub.game.item.Items")) {
            return new NewEcoItems();
        }
        return exists("com.willfp.eco.core.items.Items") ? new OldEcoItems() : null;
    }

    static boolean exists(String className) {
        try {
            Class.forName(className, false, EcoItems.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError missing) {
            return false;
        }
    }
}
