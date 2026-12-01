package org.springframework.content.jpa;

/**
 * One binary content row in {@link org.springframework.content.jpa.store.JpaContentStore} ({@code id}, {@code content}).
 * Rows are persisted in the plural table {@link #TABLE_NAME}.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
public final class JpaContentBlob {

    public static final String TABLE_NAME = "SPRING_CONTENT_BLOBS";

    private JpaContentBlob() {
    }
}