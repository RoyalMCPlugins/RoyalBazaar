package com.mystipixel.royalbazaar.hooks;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;

/** Bukkit reads every method of a listener when it registers it, which fails if one names a missing plugin's class. */
class ListenersWithoutOptionalPluginsTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "com.mystipixel.royalbazaar.RoyalBazaarPlugin",
            "com.mystipixel.royalbazaar.gui.BazaarGuiListener",
            "com.mystipixel.royalbazaar.gui.TextInput",
            "com.mystipixel.royalbazaar.hooks.LibreforgeTriggers",
            "com.mystipixel.royalbazaar.hooks.SkyblockGate",
            "com.mystipixel.royalbazaar.service.OrderListener",
            "com.mystipixel.royalbazaar.service.ReturnsListener"})
    void listenerCanBeRegistered(String name) throws Exception {
        try (WithoutPackages loader = new WithoutPackages("com.willfp.", "wiki.ecohub.",
                "com.mystipixel.royalskyblock.", "com.mystipixel.royalsacks.")) {
            Class<?> listener = loader.loadClass(name);
            assertSame(loader, listener.getClassLoader());
            assertDoesNotThrow(listener::getDeclaredMethods);
            assertDoesNotThrow(listener::getMethods);
        }
    }
}
