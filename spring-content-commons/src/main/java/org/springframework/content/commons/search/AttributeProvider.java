package org.springframework.content.commons.search;

import java.util.Map;

/**
 * Supplies entity attributes for fulltext indexing.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
public interface AttributeProvider<S> {

    Map<String, String> synchronize(S entity);
}