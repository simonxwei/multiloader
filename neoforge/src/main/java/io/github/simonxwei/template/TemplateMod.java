package io.github.simonxwei.template;

import io.github.simonxwei.template.config.TemplateConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * @see net.minecraft.server.Main
 * @see net.minecraft.data.Main
 * @see net.minecraft.server.Bootstrap
 * @see net.minecraft.core.registries.BuiltInRegistries
 */
@Mod(TemplateConstants.MOD_ID)
public final class TemplateMod {

    public TemplateMod(final IEventBus modEventBus, final ModContainer modContainer) {
        TemplateModCommon.bootstrap();
        modContainer.registerConfig(ModConfig.Type.LOCAL, TemplateConfig.SPEC);
    }
}
