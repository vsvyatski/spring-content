package org.springframework.content.s3;

import org.jspecify.annotations.NonNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * Based on AWS SDK V1 S3ObjectId.
 * <p>
 * Duplicated for backward compatibility.
 *
 * @param versionId optional S3 object version id; applicable for GET operations, not PUT
 */
public record S3ObjectId(String bucket, String key, String versionId) implements Serializable {

    @Serial
    private static final long serialVersionUID = 7566638185316287699L;

    public S3ObjectId(String bucket, String key) {
        this(bucket, key, null);
    }

    /**
     * @param bucket    the S3 bucket name which must not be null
     * @param key       the S3 key name which must not be null
     * @param versionId optional version id
     */
    public S3ObjectId {
        if (bucket == null || key == null)
            throw new IllegalArgumentException("bucket and key must be specified");
    }

    @Override
    public @NonNull String toString() {
        String result = "bucket: " + bucket + ", key: " + key;
        if (versionId != null) result += ", versionId: " + versionId;

        return result;
    }
}
