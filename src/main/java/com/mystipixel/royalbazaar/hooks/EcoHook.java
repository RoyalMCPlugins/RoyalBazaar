package com.mystipixel.royalbazaar.hooks;

import com.mystipixel.royalcommon.hooks.RoyalItemsCheck;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MusicInstrumentMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Item resolution. A bazaar id is an eco lookup key ({@code minecraft:diamond},
 * {@code ecoitem:enchanted_cobblestone}). Without eco this works vanilla-only. Only {@link OldEcoItems} and
 * {@link NewEcoItems} name eco types.
 */
public final class EcoHook {

    private final Logger logger;
    // null without an eco that can be used
    private final EcoItems eco;
    private volatile boolean warned;
    private final Map<String, Optional<ItemStack>> componentItems = new ConcurrentHashMap<>();
    private final Map<String, Optional<Material>> vanillaMaterials = new ConcurrentHashMap<>();
    private volatile Set<String> ignoredDataNamespaces = Set.of();
    // whether a stack is the plain vanilla item
    private final RoyalItemsCheck items;

    public EcoHook(Logger logger) {
        this(logger, new RoyalItemsCheck());
    }

    EcoHook(Logger logger, RoyalItemsCheck items) {
        this.logger = logger;
        this.items = items;
        boolean installed = Bukkit.getPluginManager().isPluginEnabled("eco");
        this.eco = installed ? EcoItems.pick() : null;
        if (installed && eco == null) {
            logger.warning(unsupported());
        }
    }

    public boolean isPresent() {
        return eco != null;
    }

    // Any eco API hiccup must never break a trade or a menu.
    private <T> T ask(Function<EcoItems, T> question, T otherwise) {
        if (eco == null) {
            return otherwise;
        }
        try {
            return question.apply(eco);
        } catch (LinkageError changed) {
            if (!warned) {
                warned = true;
                logger.log(Level.WARNING, unsupported(), changed);
            }
            return otherwise;
        } catch (RuntimeException ignored) {
            return otherwise;
        }
    }

    private static String unsupported() {
        Plugin eco = Bukkit.getPluginManager().getPlugin("eco");
        return "RoyalBazaar can't work with this version of eco (" + (eco == null ? "?" : eco.getPluginMeta().getVersion())
                + "), so listings of its custom items cannot be traded.";
    }

    /** Data namespaces that never make a stack non-plain (trading.ignored-data-namespaces). */
    public void setIgnoredDataNamespaces(Set<String> namespaces) {
        this.ignoredDataNamespaces = Set.copyOf(namespaces);
        items.ignoreDataFrom(namespaces);
    }

    /** A fresh stack of the id, or null if unknown. */
    public ItemStack resolve(String id, int amount) {
        if (id.contains("[")) {
            ItemStack template = componentItem(id);
            if (template == null) {
                return null;
            }
            ItemStack item = template.clone();
            item.setAmount(amount);
            return item;
        }
        // vanilla ids go straight to Bukkit: eco's lookup doesn't reliably resolve minecraft:
        Material vanilla = vanillaMaterial(id);
        if (vanilla != null) {
            return new ItemStack(vanilla, amount);
        }
        EcoItems.Item custom = customItem(id);
        ItemStack item = custom == null ? null : ask(eco -> custom.example(), null);
        if (item != null && !item.getType().isAir()) {
            item = item.clone();
            item.setAmount(amount);
            return item;
        }
        return null;
    }

    /** Vanilla ids match by material (plain stacks only), custom ids by eco. */
    public boolean matches(String id, ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return false;
        }
        if (id.contains("[")) {
            ItemStack template = componentItem(id);
            return template != null && stack.getType() == template.getType() && template.isSimilar(withoutIgnoredData(stack));
        }
        Material vanilla = vanillaMaterial(id);
        if (vanilla != null) {
            if (stack.getType() != vanilla || !items.isPlain(withoutInstrument(stack))) {
                return false;
            }
            // A custom eco item can sit on the same material (e.g. enchanted_wheat on WHEAT);
            // don't let it be sold as the plain vanilla item.
            return !ask(eco -> eco.isCustom(stack), false);
        }
        EcoItems.Item custom = customItem(id);
        return custom != null && matchesCustom(custom, stack);
    }

    // Goats drop horns of eight kinds, and one listing buys them all.
    private static ItemStack withoutInstrument(ItemStack stack) {
        if (!stack.hasItemMeta() || !(stack.getItemMeta() instanceof MusicInstrumentMeta horn)
                || horn.getInstrument() == null) {
            return stack;
        }
        ItemStack copy = stack.clone();
        horn.setInstrument(null);
        copy.setItemMeta(horn);
        return copy;
    }

    // the stack as compared with a listing: a copy without ignored data, or the stack itself
    private ItemStack withoutIgnoredData(ItemStack stack) {
        if (ignoredDataNamespaces.isEmpty() || !stack.hasItemMeta()) {
            return stack;
        }
        ItemStack copy = stack.clone();
        copy.editMeta(meta -> removeIgnoredData(meta.getPersistentDataContainer(), ignoredDataNamespaces));
        return copy;
    }

    static void removeIgnoredData(PersistentDataContainer data, Set<String> ignoredDataNamespaces) {
        for (NamespacedKey key : Set.copyOf(data.getKeys())) {
            if (ignoredDataNamespaces.contains(key.getNamespace())) {
                data.remove(key);
            }
        }
    }

    public int countHeld(Player player, String id) {
        return countHeld(player, id, 0);
    }

    /** Counts from storage slot {@code from} on; 9 leaves the hotbar out. */
    public int countHeld(Player player, String id, int from) {
        ItemStack[] slots = player.getInventory().getStorageContents();
        List<ItemStack> storage = Arrays.asList(slots).subList(Math.min(from, slots.length), slots.length);
        if (id.contains("[")) {
            int total = 0;
            for (ItemStack stack : storage) {
                if (matches(id, stack)) {
                    total += stack.getAmount();
                }
            }
            return total;
        }
        Material vanilla = vanillaMaterial(id);
        EcoItems.Item custom = vanilla == null ? customItem(id) : null;
        if (vanilla == null && custom == null) {
            return 0;
        }
        int total = 0;
        for (ItemStack stack : storage) {
            if (stack == null || stack.getType().isAir()) {
                continue;
            }
            // cheap type check first: most slots hold something else
            if (vanilla != null ? stack.getType() == vanilla && matches(id, stack) : matchesCustom(custom, stack)) {
                total += stack.getAmount();
            }
        }
        return total;
    }

    // Paper parses the same item/component syntax as /give; never match only the material.
    private ItemStack componentItem(String id) {
        return componentItems.computeIfAbsent(id, input -> {
            try {
                ItemStack item = Bukkit.getItemFactory().createItemStack(input);
                return item.getType().isAir() ? Optional.empty() : Optional.of(item);
            } catch (IllegalArgumentException invalid) {
                // once per id: the result is cached, and a silent miss leaves a listing nobody can trade
                java.util.logging.Logger log = Bukkit.getLogger();
                if (log != null) {
                    log.warning("[RoyalBazaar] Item '" + input + "' is not valid /give syntax, so its listing"
                            + " cannot be traded: " + invalid.getMessage());
                }
                return Optional.empty();
            }
        }).orElse(null);
    }

    // looked up once per count rather than once per slot
    private EcoItems.Item customItem(String id) {
        return ask(eco -> eco.lookup(id), null);
    }

    private boolean matchesCustom(EcoItems.Item custom, ItemStack stack) {
        return ask(eco -> custom.matches(stack), false);
    }

    // Material.matchMaterial upper-cases and runs two regex replaces; ids are few and fixed, so remember them
    private Material vanillaMaterial(String id) {
        return vanillaMaterials.computeIfAbsent(id, EcoHook::parseVanilla).orElse(null);
    }

    private static Optional<Material> parseVanilla(String id) {
        String raw = id;
        if (id.contains(":")) {
            String ns = id.substring(0, id.indexOf(':'));
            if (!ns.equalsIgnoreCase("minecraft")) {
                return Optional.empty(); // custom namespace, resolved via eco
            }
            raw = id.substring(id.indexOf(':') + 1);
        }
        Material material = Material.matchMaterial(raw);
        return (material != null && !material.isAir()) ? Optional.of(material) : Optional.empty();
    }
}
