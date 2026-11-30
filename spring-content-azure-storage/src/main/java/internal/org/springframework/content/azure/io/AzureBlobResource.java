package internal.org.springframework.content.azure.io;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.specialized.BlockBlobClient;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.content.commons.io.DeletableResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.WritableResource;
import org.springframework.util.Assert;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;

@NullMarked
public class AzureBlobResource implements WritableResource, DeletableResource {

    private final BlobServiceClient client;
    private final Resource delegate;
    private final String bucket;

    public AzureBlobResource(BlobServiceClient client, String bucket, Resource delegate) {
        Assert.notNull(client, "client must be specified");
        Assert.hasText(bucket, "bucket must be specified");
        Assert.isInstanceOf(WritableResource.class, delegate);
        this.client = client;
        this.bucket = bucket;
        this.delegate = delegate;
    }

    private BlockBlobClient blockBlobClient() {
        String blobName = getFilename();
        Assert.notNull(blobName, "blob name required");
        return client.getBlobContainerClient(bucket).getBlobClient(blobName).getBlockBlobClient();
    }

    @Override
    public boolean exists() {
        String blobName = getFilename();
        if (blobName == null) {
            return delegate.exists();
        }
        return blockBlobClient().exists();
    }

    @Override
    public boolean isReadable() {
        return delegate.isReadable();
    }

    @Override
    public boolean isOpen() {
        return delegate.isOpen();
    }

    @Override
    public URL getURL() throws IOException {
        return delegate.getURL();
    }

    @Override
    public URI getURI() throws IOException {
        return delegate.getURI();
    }

    @Override
    public File getFile() throws IOException {
        return delegate.getFile();
    }

    @Override
    public long contentLength() throws IOException {
        String blobName = getFilename();
        if (blobName == null) {
            return delegate.contentLength();
        }
        if (!blockBlobClient().exists()) {
            return 0;
        }
        return blockBlobClient().getProperties().getBlobSize();
    }

    @Override
    public long lastModified() throws IOException {
        return delegate.lastModified();
    }

    @Override
    public Resource createRelative(String relativePath) throws IOException {
        return delegate.createRelative(relativePath);
    }

    @Override
    public @Nullable String getFilename() {
        return delegate.getFilename();
    }

    @Override
    public String getDescription() {
        return delegate.getDescription();
    }

    @Override
    public InputStream getInputStream() throws IOException {
        String blobName = getFilename();
        if (blobName == null) {
            return delegate.getInputStream();
        }
        return blockBlobClient().openInputStream();
    }

    @Override
    public void delete() {
        if (delegate.exists()) {
            String filename = getFilename();
            if (filename != null) {
                client.getBlobContainerClient(bucket).getBlobClient(filename).delete();
            }
        }
    }

    @Override
    public boolean isWritable() {
        return ((WritableResource) delegate).isWritable();
    }

    @Override
    public OutputStream getOutputStream() throws IOException {
        String blobName = getFilename();
        if (blobName == null) {
            return ((WritableResource) delegate).getOutputStream();
        }
        return new ReplaceBlobOutputStream(blockBlobClient());
    }

    /**
     * Spring Cloud Azure blob {@link OutputStream} implementations can leave trailing bytes when replaced
     * content is shorter; upload the full buffer on close so overwrite matches other backends.
     */
    private static final class ReplaceBlobOutputStream extends OutputStream {

        private final BlockBlobClient blockBlobClient;
        private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        private ReplaceBlobOutputStream(BlockBlobClient blockBlobClient) {
            this.blockBlobClient = blockBlobClient;
        }

        @Override
        public void write(int b) {
            buffer.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            buffer.write(b, off, len);
        }

        @Override
        public void close() {
            byte[] bytes = buffer.toByteArray();
            BlobContainerClient container = blockBlobClient.getContainerClient();
            if (!container.exists()) {
                container.create();
            }
            if (blockBlobClient.exists()) {
                blockBlobClient.delete();
            }
            blockBlobClient.upload(new ByteArrayInputStream(bytes), bytes.length, true);
        }
    }
}
