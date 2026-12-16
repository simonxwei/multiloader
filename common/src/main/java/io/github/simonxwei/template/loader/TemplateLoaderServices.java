package io.github.simonxwei.template.loader;

import io.github.simonxwei.template.TemplateConstants;

import java.util.ServiceLoader;

// Load Loader-specific implementations without exposing Loader APIs to common code.
public final class TemplateLoaderServices {

    public static final TemplateLoaderHelper HELPER;

    private TemplateLoaderServices() {}

    private static <T> T load(final Class<T> serviceClass) {
        final T loadedService = ServiceLoader
                .load(serviceClass, TemplateLoaderServices.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No provider found for service '" + serviceClass.getName() + "'."));
        TemplateConstants.LOGGER.debug(
                "Loaded service provider '{}' for '{}'.",
                loadedService.getClass().getName(),
                serviceClass.getName()
        );
        return loadedService;
    }

    static {
        HELPER = load(TemplateLoaderHelper.class);
    }
}
