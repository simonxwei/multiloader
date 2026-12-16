package io.github.simonxwei.template.client;

import io.github.simonxwei.template.TemplateConstants;
import io.github.simonxwei.template.loader.TemplateLoaderServices;

/**
 * @see net.minecraft.client.ClientBootstrap
 */
public final class TemplateModCommonClient {

    private TemplateModCommonClient() {}

    public static void bootstrap() {
        TemplateConstants.LOGGER.info(
                "Bootstrapping '{}' client on '{}' ('{}').",
                TemplateConstants.MOD_NAME,
                TemplateLoaderServices.HELPER.getLoaderName(),
                TemplateLoaderServices.HELPER.getEnvironmentName()
        );
    }
}
