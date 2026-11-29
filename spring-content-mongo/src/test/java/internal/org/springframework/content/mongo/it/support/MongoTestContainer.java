package internal.org.springframework.content.mongo.it.support;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.apache.commons.lang3.StringUtils;
import org.testcontainers.mongodb.MongoDBContainer;

/**
 * Shared Testcontainers MongoDB replica set for mongo store ITs and dependent modules.
 *
 * @author Vladimir Svyatski
 */
public class MongoTestContainer extends MongoDBContainer {

    public static final String DOCKER_IMAGE = "mongo:7.0.48";

    private MongoTestContainer() {
        super(DOCKER_IMAGE);
        start();
    }

    public static String getTestDbName() {
        return StringUtils.substringAfterLast(Singleton.INSTANCE.getReplicaSetUrl(), "/");
    }

    public static String getTestDbUrl() {
        return StringUtils.substringBeforeLast(Singleton.INSTANCE.getReplicaSetUrl(), "/");
    }

    public static MongoClient getMongoClient() {
        return MongoClients.create(getTestDbUrl());
    }

    @SuppressWarnings("unused") // Serializable safe singleton usage
    protected MongoTestContainer readResolve() {
        return Singleton.INSTANCE;
    }

    private static class Singleton {
        private static final MongoTestContainer INSTANCE = new MongoTestContainer();
    }
}
