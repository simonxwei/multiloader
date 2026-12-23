package io.github.simonxwei.template.client;

import io.github.simonxwei.template.TemplateConstants;
import io.github.simonxwei.template.loader.TemplateLoaderServices;

/**
 * @see net.minecraft.client.main.Main
 * @see net.minecraft.client.data.Main
 * @see net.minecraft.client.ClientBootstrap
 * @see net.minecraft.client.core.registries.BuiltInClientRegistries
 * @see net.minecraft.client.gui.screens.MenuScreens
 */
public final class TemplateModClientCommon {

    private TemplateModClientCommon() {}

    public static void bootstrap() {
        TemplateConstants.LOGGER.info(
                "Bootstrapping '{}' client on '{}' ('{}').",
                TemplateConstants.MOD_NAME,
                TemplateLoaderServices.HELPER.getLoaderName(),
                TemplateLoaderServices.HELPER.getEnvironmentName()
        );
    }
}
