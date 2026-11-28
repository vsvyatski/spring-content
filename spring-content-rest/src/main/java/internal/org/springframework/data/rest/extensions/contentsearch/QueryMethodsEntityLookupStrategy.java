package internal.org.springframework.data.rest.extensions.contentsearch;

import org.springframework.content.rest.FulltextEntityLookupQuery;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.support.RepositoryInvoker;
import org.springframework.data.rest.webmvc.RootResourceInformation;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class QueryMethodsEntityLookupStrategy {

    private static final String CONTENT_IDS = "contentIds";

    public void lookup(RootResourceInformation rri, RepositoryInformation ri, List<Object> contentIds, List<Object> results) {
        RepositoryInvoker invoker = rri.getInvoker();
        if (invoker == null) {
            return;
        }

        ri.getQueryMethods().stream()
            .filter(m -> m.getAnnotation(FulltextEntityLookupQuery.class) != null)
            .forEach(m -> {
                int size = contentIds.size();

                for (int i = 0; i < size; ) {
                    int lowerBound = i;
                    int upperBound = (Math.min(lowerBound + 250, size));

                    List<Object> subset = contentIds.subList(lowerBound, upperBound);

                    Map<String, List<Object>> map = Collections.singletonMap(CONTENT_IDS, subset);
                    MultiValueMap<String, ?> args = new LinkedMultiValueMap<>(map);
                    Optional<Object> partialResults = invoker.invokeQueryMethod(m, args, Pageable.unpaged(), Sort.unsorted());
                    partialResults.ifPresent(o -> {
                        if (o instanceof List<?> list) {
                            results.addAll(list);
                        }
                    });

                    i += 250;
                }
            });
    }
}
