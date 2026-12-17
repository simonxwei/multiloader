package io.github.simonxwei.template.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * @see net.minecraft.client.main.Main
 * @see net.minecraft.client.data.Main
 * @see net.minecraft.client.ClientBootstrap
 * @see net.minecraft.client.core.registries.BuiltInClientRegistries
 * @see net.minecraft.client.gui.screens.MenuScreens
 */
@Environment(EnvType.CLIENT)
public final class TemplateModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TemplateModClientCommon.bootstrap();
    }
}
