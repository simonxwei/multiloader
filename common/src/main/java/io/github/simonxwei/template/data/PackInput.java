
package io.github.simonxwei.template.data;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.nio.file.Path;

/**
 * @see net.minecraft.data.PackOutput
 */
public final class PackInput {

    private PackInput() {}

    public static PackInput create() {
        return new PackInput();
    }

    public Path getInputFolder() {
        return Path.of("");
    }

    public Path getInputFolder(final Target target) {
        return this.getInputFolder().resolve(target.directory);
    }

    public PathProvider createDataPackPathProvider(final String kind) {
        return this.createPathProvider(Target.DATA_PACK, kind);
    }

    public PathProvider createResourcePackPathProvider(final String kind) {
        return this.createPathProvider(Target.RESOURCE_PACK, kind);
    }

    public PathProvider createReportsPackPathProvider(final String kind) {
        return this.createPathProvider(Target.REPORTS, kind);
    }

    public PathProvider createPathProvider(final Target target, final String kind) {
        return new PathProvider(this, target, kind);
    }

    public static class PathProvider {

        private final Path root;
        private final String kind;

        private PathProvider(final PackInput input, final Target target, final String kind) {
            this.root = input.getInputFolder(target);
            this.kind = kind;
        }

        public Path png(final Identifier element) {
            return this.file(element, "png");
        }

        public Path json(final ResourceKey<?> element) {
            return this.json(element.identifier());
        }

        public Path json(final Identifier element) {
            return this.file(element, "json");
        }

        public Path file(final Identifier element, final String extension) {
            return element.withPath(path -> this.kind + "/" + path + "." + extension).resolveAgainst(this.root);
        }
    }

    public enum Target {
        DATA_PACK("data"),
        RESOURCE_PACK("assets"),
        REPORTS("reports");

        private final String directory;

        Target(final String directory) {
            this.directory = directory;
        }
    }
}
