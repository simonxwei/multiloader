package io.github.simonxwei.template;

import io.github.simonxwei.template.loader.TemplateLoaderServices;

/**
 * @see net.minecraft.server.Main
 * @see net.minecraft.data.Main
 * @see net.minecraft.server.Bootstrap
 * @see net.minecraft.core.registries.BuiltInRegistries
 */
public final class TemplateModCommon {

    private TemplateModCommon() {}

    public static void bootstrap() {
        TemplateConstants.LOGGER.info(
                "Bootstrapping '{}' on '{}' ('{}').",
                TemplateConstants.MOD_NAME,
                TemplateLoaderServices.HELPER.getLoaderName(),
                TemplateLoaderServices.HELPER.getEnvironmentName()
        );
    }
}
