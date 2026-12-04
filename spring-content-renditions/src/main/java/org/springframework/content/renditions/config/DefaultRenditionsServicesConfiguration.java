package org.springframework.content.renditions.config;

import internal.org.springframework.renditions.pdf.PDFServiceImpl;
import internal.org.springframework.renditions.poi.POIServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.renditions.poi.PDFService;
import org.springframework.renditions.poi.POIService;

/**
 * Default {@link PDFService} and {@link POIService} beans for renditions.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
@Configuration
public class DefaultRenditionsServicesConfiguration {

    @Bean
    public PDFService pdfService() {
        return new PDFServiceImpl();
    }

    @Bean
    public POIService poiService() {
        return new POIServiceImpl();
    }
}