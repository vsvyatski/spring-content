package org.springframework.content.renditions.io;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.channels.ReadableByteChannel;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Represents an input stream provided by a renderer as a resource.
 *
 * @author Vladimir Svyatski
 */
@NullMarked
public class RenderedResource extends InputStreamResource {

    private final Resource original;
    private final long lastModified;

    public RenderedResource(InputStream rendition, Resource original) {
        super(Objects.requireNonNull(rendition, "rendition must not be null"));
        this.original = Objects.requireNonNull(original, "original must not be null");
        this.lastModified = ZonedDateTime.now().toInstant().toEpochMilli();
    }

    @Override
    public long contentLength() throws IOException {
        return -1L;
    }

    @Override
    public long lastModified() {
        return lastModified;
    }

    @Override
    public boolean exists() {
        return original.exists();
    }

    @Override
    public boolean isReadable() {
        return original.isReadable();
    }

    @Override
    public boolean isOpen() {
        return original.isOpen();
    }

    @Override
    public boolean isFile() {
        return original.isFile();
    }

    @Override
    public URL getURL() throws IOException {
        return original.getURL();
    }

    @Override
    public URI getURI() throws IOException {
        return original.getURI();
    }

    @Override
    public File getFile() throws IOException {
        return original.getFile();
    }

    @Override
    public ReadableByteChannel readableChannel() throws IOException {
        return original.readableChannel();
    }

    @Override
    public Resource createRelative(String relativePath) throws IOException {
        return original.createRelative(relativePath);
    }

    @Override
    @Nullable
    public String getFilename() {
        return original.getFilename();
    }

    @Override
    public String getDescription() {
        return original.getDescription();
    }
}
