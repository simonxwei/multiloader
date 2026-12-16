package io.github.simonxwei.template.data.lang;

@FunctionalInterface
public interface TemplateLanguageProvider {

    void add(final String key, final String value);
}
