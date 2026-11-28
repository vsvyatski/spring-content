package internal.org.springframework.content.rest.utils;

import org.atteo.evo.inflector.English;
import org.jspecify.annotations.Nullable;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.support.Repositories;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.util.StringUtils;

import java.util.Optional;
import java.util.function.Predicate;

public final class RepositoryUtils {

    private RepositoryUtils() {
    }

    public static String repositoryPath(RepositoryInformation info) {
        Class<?> clazz = info.getRepositoryInterface();
        RepositoryRestResource annotation = AnnotationUtils.findAnnotation(clazz, RepositoryRestResource.class);
        String path = annotation == null ? null : annotation.path().trim();
        path = StringUtils.hasText(path) ? path : English
            .plural(StringUtils.uncapitalize(info.getDomainType().getSimpleName()));
        return path;
    }

    public static @Nullable RepositoryInformation findRepositoryInformation(
        Repositories repositories, String repository) {

        return findRepositoryInformation(repositories, info -> repository.equals(repositoryPath(info)));
    }

    public static @Nullable RepositoryInformation findRepositoryInformation(
        Repositories repositories, Class<?> domainObjectClass) {

        return findRepositoryInformation(repositories, info -> domainObjectClass.equals(info.getDomainType()));
    }

    private static @Nullable RepositoryInformation findRepositoryInformation(
        Repositories repositories, Predicate<RepositoryInformation> matches) {

        for (Class<?> clazz : repositories) {
            Optional<RepositoryInformation> candidate = repositories.getRepositoryInformationFor(clazz);
            if (candidate.isEmpty()) {
                continue;
            }
            RepositoryInformation info = candidate.get();
            if (matches.test(info)) {
                return info;
            }
        }
        return null;
    }
}
