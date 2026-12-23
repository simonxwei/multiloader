package io.github.simonxwei.template.assets.textures;

import io.github.simonxwei.template.TemplateConstants;
import io.github.simonxwei.template.data.PackInput;
import net.minecraft.data.PackOutput;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Objects;

/**
 * @see net.minecraft.data.tags.VanillaBlockTagsProvider
 * @see net.minecraft.client.gui.components.LogoRenderer
 */
public final class BannerTexturesProvider extends TexturesProvider {

    private static final String KIND = "textures/gui/title";

    private final BannerRenderer renderer;

    public BannerTexturesProvider(final PackOutput output) {
        super(output, "banner");
        this.renderer = new BannerRenderer(BannerLayout.vanilla());
    }

    @Override
    protected Path getTextureOutputPath(final PackOutput output) {
        return output.getOutputFolder().resolve("banner.png");
    }

    @Override
    protected Path getTextureInputPathA(final PackInput input) {
        return this.getTextureInputPath(input, KIND, TemplateConstants.MOD_ID);
    }

    @Override
    protected Path getTextureInputPathB(final PackInput input) {
        return this.getTextureInputPath(input, KIND, "edition");
    }

    @Override
    protected byte[] compose(final InputStream textureA, final InputStream textureB) throws IOException {
        return this.renderer.compose(textureA, textureB);
    }

    /**
     * @see net.minecraft.client.gui.components.LogoRenderer
     */
    private record BannerRenderer(BannerLayout layout) {

        private BannerRenderer {
            Objects.requireNonNull(layout, "layout");
        }

        private byte[] compose(final InputStream logoTexture, final InputStream editionTexture) throws IOException {
            final BufferedImage logo = readImage(logoTexture, "logo");
            final BufferedImage edition = readImage(editionTexture, "edition");

            final int textureScale = getTextureScale(logo, edition);

            final int outputWidth = scaleDimension(textureScale, this.layout.canvasWidth(), "Banner texture width");
            final int outputHeight = scaleDimension(textureScale, this.layout.canvasHeight(), "Banner texture height");

            final BufferedImage banner = new BufferedImage(outputWidth, outputHeight, BufferedImage.TYPE_INT_ARGB);

            final BannerGraphicsExtractor graphics = new BannerGraphicsExtractor(banner, textureScale);

            this.extractRenderState(graphics, logo, edition);

            final ByteArrayOutputStream output = new ByteArrayOutputStream();
            if (!ImageIO.write(banner, "png", output)) {
                throw new IOException("No PNG writer is available for the composed Banner texture.");
            }

            return output.toByteArray();
        }

        private void extractRenderState(final BannerGraphicsExtractor graphics, final BufferedImage logo, final BufferedImage edition) {
            final Size logoRenderSize = this.layout.logoRenderSize();
            final int logoX = this.layout.canvasWidth() / 2 - logoRenderSize.width() / 2;

            graphics.blit(logo, logoX, this.layout.heightOffset(), logoRenderSize.width(), logoRenderSize.height(), BlitMode.COPY);

            final Size editionRenderSize = this.layout.editionRenderSize();
            final int editionX = this.layout.canvasWidth() / 2 - editionRenderSize.width() / 2;
            final int editionY = this.layout.heightOffset() + logoRenderSize.height() - this.layout.editionLogoOverlap();

            graphics.blit(edition, editionX, editionY, editionRenderSize.width(), editionRenderSize.height(), BlitMode.SRC_OVER);
        }

        private static BufferedImage readImage(final InputStream texture, final String name) throws IOException {
            if (texture == null) {
                throw new IOException("Missing " + name + " texture input stream.");
            }

            final BufferedImage image = ImageIO.read(texture);
            if (image == null) {
                throw new IOException("Unable to decode " + name + " texture from its input stream.");
            }

            return image;
        }

        private int getTextureScale(final BufferedImage logo, final BufferedImage edition) throws IOException {
            final Size logoTextureSize = this.layout.logoTextureSize();

            if (logo.getWidth() % logoTextureSize.width() != 0) {
                throw new IOException("Logo texture width must be a positive multiple of %s, but was %s.".formatted(logoTextureSize.width(), logo.getWidth()));
            }

            final int textureScale = logo.getWidth() / logoTextureSize.width();
            if (textureScale < 1) {
                throw new IOException("Logo texture scale must be at least 1.");
            }

            final int expectedLogoHeight = scaleDimension(textureScale, logoTextureSize.height(), "Expected Logo texture height");

            if (logo.getHeight() != expectedLogoHeight) {
                throw new IOException("Logo texture must be [%s, %s] at scale %s, but was [%s, %s].".formatted(logoTextureSize.width(), expectedLogoHeight, textureScale, logo.getWidth(), logo.getHeight()));
            }

            final Size editionTextureSize = this.layout.editionTextureSize();
            final int expectedEditionWidth = scaleDimension(textureScale, editionTextureSize.width(), "Expected Edition texture width");
            final int expectedEditionHeight = scaleDimension(textureScale, editionTextureSize.height(), "Expected Edition texture height");

            if (edition.getWidth() != expectedEditionWidth || edition.getHeight() != expectedEditionHeight) {
                throw new IOException("Edition texture must be [%s, %s] to match Logo texture scale %s, but was [%s, %s].".formatted(expectedEditionWidth, expectedEditionHeight, textureScale, edition.getWidth(), edition.getHeight()));
            }

            return textureScale;
        }

        private static int scaleDimension(final int textureScale, final int dimension, final String name) throws IOException {
            try {
                return Math.multiplyExact(textureScale, dimension);
            } catch (ArithmeticException exception) {
                throw new IOException(name + " exceeds supported image dimensions.", exception);
            }
        }
    }

    /**
     * @see net.minecraft.client.gui.GuiGraphicsExtractor
     */
    private record BannerGraphicsExtractor(BufferedImage destination, int textureScale) {

        private void blit(final BufferedImage source, final int x, final int y, final int width, final int height, final BlitMode mode) {
            final int pixelX = x * this.textureScale;
            final int pixelY = y * this.textureScale;
            final int pixelWidth = width * this.textureScale;
            final int pixelHeight = height * this.textureScale;

            switch (mode) {
                case COPY -> {
                    final int[] pixels = source.getRGB(0, 0, pixelWidth, pixelHeight, null, 0, pixelWidth);
                    this.destination.setRGB(pixelX, pixelY, pixelWidth, pixelHeight, pixels, 0, pixelWidth);
                }
                case SRC_OVER -> {
                    final Graphics2D graphics = this.destination.createGraphics();
                    try {
                        graphics.setComposite(AlphaComposite.SrcOver);
                        graphics.drawImage(source, pixelX, pixelY, pixelX + pixelWidth, pixelY + pixelHeight, 0, 0, pixelWidth, pixelHeight, null);
                    } finally {
                        graphics.dispose();
                    }
                }
            }
        }
    }

    private enum BlitMode {
        COPY,
        SRC_OVER
    }

    /**
     * @see net.minecraft.client.gui.components.LogoRenderer
     */
    private record BannerLayout(Size logoRenderSize, Size logoTextureSize, Size editionRenderSize, Size editionTextureSize, int canvasWidth, int editionLogoOverlap, int heightOffset) {

        private BannerLayout {
            Objects.requireNonNull(logoRenderSize, "logoRenderSize");
            Objects.requireNonNull(logoTextureSize, "logoTextureSize");
            Objects.requireNonNull(editionRenderSize, "editionRenderSize");
            Objects.requireNonNull(editionTextureSize, "editionTextureSize");

            if (canvasWidth <= 0) {
                throw new IllegalArgumentException("'canvasWidth' must be positive.");
            }

            final int maxOverlap = Math.min(logoRenderSize.height(), editionRenderSize.height());
            if (editionLogoOverlap < 0 || editionLogoOverlap > maxOverlap) {
                throw new IllegalArgumentException("Edition overlap must be in [%s, %s].".formatted(0, maxOverlap));
            }

            if (heightOffset < 0) {
                throw new IllegalArgumentException("'heightOffset' cannot be negative.");
            }

            if (logoRenderSize.width() > logoTextureSize.width() || logoRenderSize.height() > logoTextureSize.height()) {
                throw new IllegalArgumentException("'logoRenderSize' cannot exceed 'logoTextureSize'.");
            }

            if (editionRenderSize.width() > editionTextureSize.width() || editionRenderSize.height() > editionTextureSize.height()) {
                throw new IllegalArgumentException("'editionRenderSize' cannot exceed 'editionTextureSize'.");
            }

            if (canvasWidth < Math.max(logoRenderSize.width(), editionRenderSize.width())) {
                throw new IllegalArgumentException("'canvasWidth' must accommodate both centered render regions.");
            }

            try {
                calculateCanvasHeight(logoRenderSize, editionRenderSize, editionLogoOverlap, heightOffset);
            } catch (ArithmeticException exception) {
                throw new IllegalArgumentException("'BannerLayout' exceeds supported dimensions.", exception);
            }
        }

        public static BannerLayout vanilla() {
            return new BannerLayout(
                    new Size(256, 44),
                    new Size(256, 64),
                    new Size(128, 14),
                    new Size(128, 16),
                    256,
                    7,
                    0
            );
        }

        private int canvasHeight() {
            return calculateCanvasHeight(this.logoRenderSize, this.editionRenderSize, this.editionLogoOverlap, this.heightOffset);
        }

        private static int calculateCanvasHeight(final Size logoRenderSize, final Size editionRenderSize, final int editionLogoOverlap, final int heightOffset) {
            final int logoBottom = Math.addExact(heightOffset, logoRenderSize.height());
            final int editionY = logoBottom - editionLogoOverlap;
            final int editionBottom = Math.addExact(editionY, editionRenderSize.height());
            return Math.max(logoBottom, editionBottom);
        }
    }

    private record Size(int width, int height) {
        private Size {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("'Size' must be positive.");
            }
        }
    }
}
