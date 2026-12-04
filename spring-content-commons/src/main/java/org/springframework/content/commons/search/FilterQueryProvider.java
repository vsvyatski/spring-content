package org.springframework.content.commons.search;

import java.util.Map;

/**
 * Supplies filter queries for fulltext search.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
public interface FilterQueryProvider {

    Map<String, Object> filterQueries(Class<?> entity);
}