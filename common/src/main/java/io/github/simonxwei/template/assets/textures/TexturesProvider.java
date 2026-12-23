
package io.github.simonxwei.template.assets.textures;

import com.google.common.hash.Hashing;
import io.github.simonxwei.template.TemplateConstants;
import io.github.simonxwei.template.data.PackInput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

/**
 * @see net.minecraft.data.tags.TagsProvider
 */
public abstract class TexturesProvider implements DataProvider {

    private final PackOutput output;
    private final PackInput input;
    private final String task;

    protected TexturesProvider(final PackOutput output, final String task) {
        this.output = output;
        this.input = PackInput.create();
        this.task = task;
    }

    protected abstract Path getTextureOutputPath(final PackOutput output);

    @Nullable
    protected Path getTextureInputPathA(final PackInput input) {
        return null;
    }

    @Nullable
    protected Path getTextureInputPathB(final PackInput input) {
        return null;
    }

    protected Path getTextureInputPath(final PackInput input, final String kind, final String element) {
        return this.getTextureInputPath(input, kind, TemplateConstants.id(element));
    }

    protected Path getTextureInputPath(final PackInput input, final String kind, final Identifier element) {
        return input.createResourcePackPathProvider(kind).png(element);
    }

    protected byte[] compose(final InputStream textureA, final InputStream textureB) throws IOException {
        return textureA.readAllBytes();
    }

    @Override
    public String getName() {
        return "Textures (%s)".formatted(this.task);
    }

    @Override
    public final CompletableFuture<?> run(final CachedOutput cache) {
        final Path inputPathA = this.getTextureInputPathA(this.input);
        final Path inputPathB = this.getTextureInputPathB(this.input);
        final Path outputPath = this.getTextureOutputPath(this.output);

        try (
                final InputStream textureA = this.openTexture(inputPathA);
                final InputStream textureB = this.openTexture(inputPathB)
        ) {
            if (textureA == null && textureB == null) {
                Files.deleteIfExists(outputPath);
                TemplateConstants.LOGGER.info("{}: No textures available, skipping generation.", this.getName());
                return CompletableFuture.completedFuture(null);
            }

            final byte[] image;

            if (textureA == null) {
                image = textureB.readAllBytes();
            } else if (textureB == null) {
                image = textureA.readAllBytes();
            } else {
                image = this.compose(textureA, textureB);
            }

            cache.writeIfNeeded(outputPath, image, Hashing.sha256().hashBytes(image));

            return CompletableFuture.completedFuture(null);
        } catch (final IOException exception) {
            return CompletableFuture.failedFuture(exception);
        }
    }

    @Nullable
    private InputStream openTexture(final @Nullable Path intputPath) {
        if (intputPath == null) {
            return null;
        }
        final String fixedInputPath = intputPath.toString().replace('\\', '/');
        return TexturesProvider.class.getClassLoader().getResourceAsStream(fixedInputPath);
    }
}
