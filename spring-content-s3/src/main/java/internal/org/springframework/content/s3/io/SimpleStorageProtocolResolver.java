package internal.org.springframework.content.s3.io;

import org.jspecify.annotations.NonNull;
import org.springframework.core.io.ProtocolResolver;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import software.amazon.awssdk.services.s3.S3Client;

/**
 * @author Agim Emruli
 * @author Alain Sahli
 * @since 1.0
 */
public class SimpleStorageProtocolResolver implements ProtocolResolver {

    private final S3Client amazonS3;
    private final TaskExecutor taskExecutor = new SyncTaskExecutor();

    public SimpleStorageProtocolResolver(S3Client amazonS3) {
        this.amazonS3 = amazonS3;
    }

    @Override
    public Resource resolve(@NonNull String location, @NonNull ResourceLoader resourceLoader) {
        if (SimpleStorageNameUtils.isSimpleStorageResource(location)) {
            return new SimpleStorageResource(this.amazonS3,
                SimpleStorageNameUtils.getBucketNameFromLocation(location),
                SimpleStorageNameUtils.getObjectNameFromLocation(location),
                this.taskExecutor,
                SimpleStorageNameUtils.getVersionIdFromLocation(location));
        } else {
            return null;
        }
    }
}
