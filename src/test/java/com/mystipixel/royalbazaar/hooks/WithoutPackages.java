package com.mystipixel.royalbazaar.hooks;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;

/** Loads the plugin's own classes again, on a server where the classes of these packages don't exist. */
final class WithoutPackages extends URLClassLoader {

    private static final URL CLASSES = EcoHook.class.getProtectionDomain().getCodeSource().getLocation();

    private final List<String> missing;

    WithoutPackages(String... missing) {
        super(new URL[]{CLASSES}, WithoutPackages.class.getClassLoader());
        this.missing = List.of(missing);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        if (missing.stream().anyMatch(name::startsWith)) {
            throw new ClassNotFoundException(name);
        }
        if (name.startsWith("com.mystipixel.royalbazaar.")) {
            synchronized (getClassLoadingLock(name)) {
                Class<?> loaded = findLoadedClass(name);
                return loaded != null ? loaded : findClass(name);
            }
        }
        return super.loadClass(name, resolve);
    }
}
