package io.github.simonxwei.template.loader;

public interface TemplateLoaderHelper {

    String getLoaderName();

    boolean isModLoaded(final String id);

    boolean isDevelopmentEnvironment();

    default String getEnvironmentName() {
        return this.isDevelopmentEnvironment() ? "Development" : "Production";
    }
}
