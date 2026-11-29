package org.springframework.content.renditions.config;

import internal.org.springframework.content.commons.renditions.RenditionServiceImpl;
import internal.org.springframework.renditions.pdf.PDFServiceImpl;
import internal.org.springframework.renditions.poi.POIServiceImpl;
import org.springframework.content.commons.renditions.RenditionProvider;
import org.springframework.content.commons.renditions.RenditionService;
import org.springframework.content.renditions.renderers.PdfToJpegRenderer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.renditions.poi.PDFService;
import org.springframework.renditions.poi.POIService;

@Configuration
@ComponentScan(basePackageClasses = PdfToJpegRenderer.class)
public class RenditionsConfiguration {

    @Bean
    public PDFService pdfService() {
        return new PDFServiceImpl();
    }

    @Bean
    public POIService poiService() {
        return new POIServiceImpl();
    }

    @Bean
    public RenditionService renditionService(RenditionProvider... providers) {
        return new RenditionServiceImpl(providers);
    }
}
