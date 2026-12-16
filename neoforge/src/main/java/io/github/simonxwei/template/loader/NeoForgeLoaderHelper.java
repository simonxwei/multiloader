package io.github.simonxwei.template.loader;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;

public final class NeoForgeLoaderHelper implements TemplateLoaderHelper {

    public NeoForgeLoaderHelper() {}

    @Override
    public String getLoaderName() {
        return "NeoForge";
    }

    @Override
    public boolean isModLoaded(final String id) {
        return ModList.get().isLoaded(id);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.getCurrent().isProduction();
    }
}
