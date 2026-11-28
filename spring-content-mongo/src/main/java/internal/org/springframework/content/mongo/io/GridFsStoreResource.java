package internal.org.springframework.content.mongo.io;

import com.mongodb.client.gridfs.model.GridFSFile;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.NullMarked;
import org.springframework.content.commons.io.DeletableResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.WritableResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.util.Assert;

import java.io.*;
import java.net.URI;
import java.net.URL;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.springframework.data.mongodb.core.query.Query.query;
import static org.springframework.data.mongodb.gridfs.GridFsCriteria.whereFilename;

@NullMarked
public class GridFsStoreResource implements Resource, WritableResource, DeletableResource {

    private static final Log logger = LogFactory.getLog(GridFsStoreResource.class);

    private final String location;
    private final GridFsTemplate gridfs;

    public GridFsStoreResource(String location, GridFsTemplate template) {
        Assert.notNull(location, "location must be specified");
        Assert.notNull(template, "template must be specified");
        this.location = location;
        this.gridfs = template;
    }

    @Override
    public long contentLength() throws IOException {
        return requireFile().getLength();
    }

    @Override
    public String getFilename() {
        return location;
    }

    @Override
    public long lastModified() throws IOException {
        return requireFile().getUploadDate().getTime();
    }

    public Object getId() throws IOException {
        return requireFile().getId();
    }

    @Override
    public boolean exists() {
        return findFile().isPresent();
    }

    @Override
    public InputStream getInputStream() throws IOException {
        requireFile();
        return gridfs.getResource(location).getInputStream();
    }

    @Override
    public String getDescription() {
        return String.format("GridFsStoreResource [location = '%s']", location);
    }

    @Override
    public URL getURL() {
        throw new UnsupportedOperationException();
    }

    @Override
    public URI getURI() {
        throw new UnsupportedOperationException();
    }

    @Override
    public File getFile() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Resource createRelative(String relativePath) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String toString() {
        return String.format("GridFsStoreResource [location = '%s']", location);
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        PipedInputStream pipedInputStream = new PipedInputStream();
        OutputStream uploadOutputStream = newUploadOutputStream(pipedInputStream);
        startGridFsUpload(pipedInputStream);
        return uploadOutputStream;
    }

    /**
     * Starts a background thread that reads {@code pipedInputStream} and stores it in GridFS at {@link #location}.
     * Blocks until the thread is ready to consume the pipe (avoids deadlocking on an unconnected
     * {@link PipedOutputStream}).
     */
    private void startGridFsUpload(PipedInputStream pipedInputStream) {
        CountDownLatch latch = new CountDownLatch(1);
        Thread uploadThread = new Thread(() -> {
            synchronized (this) {
                latch.countDown();
                gridfs.store(pipedInputStream, location);
            }
        });
        uploadThread.start();

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn(String.format("waiting for countdown latch for resource %s", location), e);
        }
    }

    private OutputStream newUploadOutputStream(PipedInputStream pipedInputStream) throws IOException {
        AtomicBoolean firstWrite = new AtomicBoolean(true);

        return new PipedOutputStream(pipedInputStream) {
            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                deleteExistingOnFirstWrite(firstWrite);
                super.write(b, off, len);
            }

            @Override
            public void write(byte[] b) throws IOException {
                deleteExistingOnFirstWrite(firstWrite);
                super.write(b);
            }

            @Override
            public void write(int b) throws IOException {
                deleteExistingOnFirstWrite(firstWrite);
                super.write(b);
            }
        };
    }

    private void deleteExistingOnFirstWrite(AtomicBoolean firstWrite) {
        if (firstWrite.compareAndSet(true, false)) {
            delete();
        }
    }

    @Override
    public void delete() {
        gridfs.delete(query(whereFilename().is(location)));
    }

    @SuppressWarnings("OptionalOfNullableMisuse")
    private Optional<GridFSFile> findFile() {
        return Optional.ofNullable(gridfs.findOne(query(whereFilename().is(location))));
    }

    private GridFSFile requireFile() throws IOException {
        return findFile().orElseThrow(() -> new FileNotFoundException(
            String.format("GridFS resource not found [location = '%s']", location)));
    }
}
