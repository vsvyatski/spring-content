package org.springframework.content.test.support;

import jakarta.persistence.MappedSuperclass;

import java.util.UUID;

/**
 * {@link ContentFields} with {@link UUID} {@linkplain org.springframework.content.commons.annotations.ContentId}.
 *
 * @author Vladimir Svyatski
 */
@MappedSuperclass
public class UuidSingleContentFields extends ContentFields<UUID> {

    public UuidSingleContentFields() {
    }
}
