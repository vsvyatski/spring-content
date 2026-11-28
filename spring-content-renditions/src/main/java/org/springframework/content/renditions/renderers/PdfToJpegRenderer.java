package org.springframework.content.renditions.renderers;

import internal.org.springframework.renditions.pdf.PDFServiceImpl;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.io.FileRemover;
import org.springframework.content.commons.io.ObservableInputStream;
import org.springframework.content.commons.renditions.RenditionProvider;
import org.springframework.content.renditions.RenditionException;
import org.springframework.content.renditions.RenditionMimeTypes;
import org.springframework.renditions.poi.PDFService;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.awt.image.BufferedImage;
import java.io.*;

import static java.lang.String.format;

@Service
public class PdfToJpegRenderer implements RenditionProvider {

    private static final Log logger = LogFactory.getLog(PdfToJpegRenderer.class);

    private final PDFService pdfService;

    @Autowired
    public PdfToJpegRenderer(PDFService pdfService) {
        this.pdfService = pdfService != null ? pdfService : new PDFServiceImpl();
    }

    @Override
    public String consumes() {
        return RenditionMimeTypes.APPLICATION_PDF;
    }

    @Override
    public String[] produces() {
        return new String[] { RenditionMimeTypes.IMAGE_JPG };
    }

    @Override
    public InputStream convert(InputStream fromInputSource, String toMimeType) {
        Assert.notNull(fromInputSource, "input source must not be null");

        try (PDDocument document = pdfService.load(fromInputSource)) {
            PDFRenderer pdfRenderer = pdfService.renderer(document);
            if (document.getNumberOfPages() > 0) {
                BufferedImage bim = pdfRenderer.renderImageWithDPI(0, 300, ImageType.RGB);
                File tmp = File.createTempFile("pdfToJpegRenderer", ".tmp");
                tmp.deleteOnExit();
                try (FileOutputStream out = new FileOutputStream(tmp)) {
                    pdfService.writeImage(bim, "jpeg", out);
                } catch (IOException e) {
                    logger.error("Error writing buffered image to output stream");
                    throw new RenditionException("Error writing buffered image to output stream", e);
                }
                return new ObservableInputStream(new FileInputStream(tmp), new FileRemover(tmp));
            }
        } catch (IOException e) {
            String msg = format("Error rendering %s to %s", RenditionMimeTypes.APPLICATION_PDF,
                RenditionMimeTypes.IMAGE_JPG);
            logger.error(msg);
            throw new RenditionException(msg, e);
        }

        return null;
    }
}
