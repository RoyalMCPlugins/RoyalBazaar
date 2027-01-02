package com.mystipixel.royalbazaar.hooks;

import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** eco has other class names since 2027.01; the plugin must take the ones that are there. */
class OldAndNewEcoTest {

    private static final String OLD = "com.willfp.";
    private static final String NEW = "wiki.ecohub.";

    private static Object call(String type, String method, String... missing) throws Throwable {
        try (WithoutPackages loader = new WithoutPackages(missing)) {
            Method choice = loader.loadClass("com.mystipixel.royalbazaar.hooks." + type).getDeclaredMethod(method);
            choice.setAccessible(true);
            return choice.invoke(null);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    @Test
    void itemsComeFromTheEcoThatIsInstalled() throws Throwable {
        assertEquals("OldEcoItems", call("EcoItems", "pick", NEW).getClass().getSimpleName());
        assertEquals("NewEcoItems", call("EcoItems", "pick", OLD).getClass().getSimpleName());
        assertNull(call("EcoItems", "pick", OLD, NEW));
    }

    @Test
    void triggersAreRegisteredWithTheEcoThatIsInstalled() throws Throwable {
        assertEquals("NewTradeTriggers", registeredWith(OLD));
        assertEquals("OldTradeTriggers", registeredWith(NEW));
    }

    @Test
    void anUnknownEcoIsALinkageErrorThatTheCallerReports() {
        assertInstanceOf(LinkageError.class, assertThrows(Throwable.class,
                () -> call("TradeTriggers", "register", OLD, NEW)));
    }

    // registering needs a running eco, so look which class got that far
    private static String registeredWith(String missing) throws Throwable {
        try {
            return call("TradeTriggers", "register", missing).getClass().getSimpleName();
        } catch (Throwable needsServer) {
            for (StackTraceElement frame : needsServer.getStackTrace()) {
                if (frame.getClassName().endsWith("TradeTriggers") && frame.getMethodName().equals("<init>")) {
                    return frame.getClassName().substring(frame.getClassName().lastIndexOf('.') + 1);
                }
            }
            throw needsServer;
        }
    }
}
