package org.springframework.content.renditions.renderers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.content.commons.io.FileRemover;
import org.springframework.content.commons.io.ObservableInputStream;
import org.springframework.content.commons.renditions.RenditionProvider;
import org.springframework.content.renditions.RenditionMimeTypes;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

public class JpegToPngRenditionProviderTest {

    private RenditionProvider service;

    @BeforeEach
    public void setUp() {
        service = new JpegToPngRenditionProvider();
    }

    @Test
    public void testCanConvert() {
        assertThat(service.consumes()).isEqualTo(RenditionMimeTypes.IMAGE_JPEG);
        assertThat(Arrays.asList(service.produces())).contains(RenditionMimeTypes.IMAGE_PNG);
    }

    @Test
    public void testConvert() throws IOException {
        InputStream converted = service.convert(this.getClass().getResourceAsStream("/sample.jpeg"),
            RenditionMimeTypes.IMAGE_PNG);

        assertThat(converted.available()).isGreaterThan(0);
        assertThat(((ObservableInputStream) converted).getObservers())
            .anySatisfy(item -> assertThat(item).isInstanceOf(FileRemover.class));

        BufferedImage expectedImage = ImageIO.read(
            Objects.requireNonNull(this.getClass().getResourceAsStream("/sample.png")));
        byte[] expectedRastaData = ((DataBufferByte) expectedImage.getData().getDataBuffer()).getData();

        BufferedImage actualImage = ImageIO.read(converted);
        byte[] actualRastaData = ((DataBufferByte) actualImage.getData().getDataBuffer()).getData();

        assertThat(expectedRastaData).isEqualTo(actualRastaData);
    }
}
