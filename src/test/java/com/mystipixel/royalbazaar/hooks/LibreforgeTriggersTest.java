package com.mystipixel.royalbazaar.hooks;

import com.willfp.libreforge.LibreforgeSpigotPlugin;
import com.willfp.libreforge.LibreforgeSpigotPluginKt;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import wiki.ecohub.core.EcoInstanceKt;
import wiki.ecohub.core.plugin.EcoPlugin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class LibreforgeTriggersTest {

    // libreforge rejects data without a dispatcher, which only shows when a trade happens
    @Test
    void theTriggerDataIsAcceptedByLibreforge() {
        Player player = mock(Player.class);
        when(player.getLocation()).thenReturn(mock(Location.class));
        com.willfp.libreforge.triggers.TriggerData data;
        try (MockedStatic<LibreforgeSpigotPluginKt> libreforge = mockStatic(LibreforgeSpigotPluginKt.class)) {
            libreforge.when(LibreforgeSpigotPluginKt::getPlugin)
                    .thenReturn(mock(LibreforgeSpigotPlugin.class, RETURNS_DEEP_STUBS));
            data = OldTradeTriggers.data(player, "minecraft:wheat", null, 64, 190.5);
        }
        assertNotNull(data.getDispatcher());
        assertSame(player, data.getPlayer());
        assertEquals("minecraft:wheat", data.getText());
        assertEquals(64, data.getValue());
        assertEquals(190.5, data.getAltValue());
    }

    @Test
    void theTriggerDataIsAcceptedByTheNewEco() {
        Player player = mock(Player.class);
        when(player.getLocation()).thenReturn(mock(Location.class));
        wiki.ecohub.rules.trigger.TriggerData data;
        try (MockedStatic<EcoInstanceKt> eco = mockStatic(EcoInstanceKt.class)) {
            eco.when(EcoInstanceKt::getPlugin).thenReturn(mock(EcoPlugin.class, RETURNS_DEEP_STUBS));
            data = NewTradeTriggers.data(player, "minecraft:wheat", null, 64, 190.5);
        }
        assertSame(player, data.getDispatcher().getDispatcher());
        assertSame(player, data.getPlayer());
        assertEquals("minecraft:wheat", data.getText());
        assertEquals(64, data.getValue());
        assertEquals(190.5, data.getAltValue());
    }
}
