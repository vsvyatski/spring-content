package it.rest.embedded.id;

import org.springframework.core.convert.converter.Converter;

/**
 * Spring Data REST and Spring Content need a concrete {@link Converter} type; lambdas erase generics.
 *
 * @author Vladimir Svyatski
 */
final class StringToTestEntityIdConverter implements Converter<String, EmbeddedIdTest.TestEntityId> {

    static final StringToTestEntityIdConverter INSTANCE = new StringToTestEntityIdConverter();

    private StringToTestEntityIdConverter() {
    }

    @Override
    public EmbeddedIdTest.TestEntityId convert(String source) {
        String[] segments = source.split("_", 2);
        return new EmbeddedIdTest.TestEntityId(segments[0], segments[1]);
    }
}
