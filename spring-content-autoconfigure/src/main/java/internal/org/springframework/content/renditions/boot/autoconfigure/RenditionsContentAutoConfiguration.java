package internal.org.springframework.content.renditions.boot.autoconfigure;

import internal.org.springframework.renditions.pdf.PDFServiceImpl;
import internal.org.springframework.renditions.poi.POIServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.content.docx4j.config.Docx4jConfiguration;
import org.springframework.content.renditions.config.RenditionsConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.renditions.poi.PDFService;
import org.springframework.renditions.poi.POIService;

@Configuration
@ConditionalOnClass(RenditionsConfiguration.class)
@Import(RenditionsConfiguration.class)
public class RenditionsContentAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public PDFService pdfService() {
        return new PDFServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean
    public POIService poiService() {
        return new POIServiceImpl();
    }

    @Configuration
    @ConditionalOnClass(Docx4jConfiguration.class)
    @Import(Docx4jConfiguration.class)
    public static class Docx4jAutoConfiguration {
    }
}
