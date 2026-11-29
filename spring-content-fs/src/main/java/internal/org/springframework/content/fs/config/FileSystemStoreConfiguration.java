package internal.org.springframework.content.fs.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.convert.UriToStringConverter;
import org.springframework.content.commons.utils.PlacementService;
import org.springframework.content.commons.utils.PlacementServiceImpl;
import org.springframework.content.fs.config.FileSystemStoreConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.ConverterRegistry;

import java.util.List;

@Configuration
public class FileSystemStoreConfiguration {

    @Autowired(required = false)
    private List<FileSystemStoreConfigurer> configurers;

    @Bean
    public PlacementService filesystemStorePlacementService() {
        PlacementService conversion = new PlacementServiceImpl();
        conversion.addConverter(new UriToStringConverter());

        addConverters(conversion);
        return conversion;
    }

    protected void addConverters(ConverterRegistry registry) {
        if (configurers == null)
            return;

        for (FileSystemStoreConfigurer configurer : configurers) {
            configurer.configureStorageConverters(registry);
        }
    }
}
