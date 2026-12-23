package io.github.simonxwei.template.client;

import io.github.simonxwei.template.TemplateConstants;
import io.github.simonxwei.template.assets.textures.BannerTexturesProvider;
import io.github.simonxwei.template.data.lang.NeoForgeENUSLanguageProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * @see net.minecraft.data.Main
 * @see net.minecraft.client.data.Main
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = TemplateConstants.MOD_ID)
public final class TemplateModDataGenerator {

    private TemplateModDataGenerator() {}

    @SubscribeEvent
    public static void gatherData(final GatherDataEvent.Client event) {
        // data
        event.createProvider(NeoForgeENUSLanguageProvider::new);
        // assets
        event.createProvider(BannerTexturesProvider::new);
    }
}
