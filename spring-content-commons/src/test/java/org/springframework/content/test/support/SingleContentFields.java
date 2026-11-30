package org.springframework.content.test.support;

import jakarta.persistence.MappedSuperclass;

/**
 * {@link ContentFields} with {@link String} {@linkplain org.springframework.content.commons.annotations.ContentId}.
 *
 * @author Vladimir Svyatski
 */
@MappedSuperclass
public class SingleContentFields extends ContentFields<String> {

    public SingleContentFields() {
    }
}
