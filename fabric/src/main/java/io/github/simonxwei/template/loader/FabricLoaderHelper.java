package io.github.simonxwei.template.loader;

import net.fabricmc.loader.api.FabricLoader;

public final class FabricLoaderHelper implements TemplateLoaderHelper {

    public FabricLoaderHelper() {}

    @Override
    public String getLoaderName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(final String id) {
        return FabricLoader.getInstance().isModLoaded(id);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }
}
