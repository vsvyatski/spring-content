package org.springframework.content.renditions.renderers;

import internal.org.springframework.renditions.poi.POIServiceImpl;
import org.apache.poi.ooxml.POIXMLProperties;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.content.commons.renditions.RenditionProvider;
import org.springframework.content.renditions.RenditionException;
import org.springframework.content.renditions.RenditionMimeTypes;
import org.springframework.renditions.poi.POIService;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.io.InputStream;

import static java.lang.String.format;

@Service
public class WordToJpegRenderer implements RenditionProvider {

    private final POIService poi;

    @Autowired
    public WordToJpegRenderer(POIService poi) {
        this.poi = poi != null ? poi : new POIServiceImpl();
    }

    @Override
    public String consumes() {
        return RenditionMimeTypes.APPLICATION_OPEN_XML_WORD;
    }

    @Override
    public String[] produces() {
        return new String[]{RenditionMimeTypes.IMAGE_JPG};
    }

    @Override
    public InputStream convert(InputStream fromInputSource, String toMimeType) {
        Assert.notNull(fromInputSource, "input source must not be null");

        try (XWPFDocument wordDoc = poi.xwpfDocument(fromInputSource)) {
            POIXMLProperties props = wordDoc.getProperties();
            return props.getThumbnailImage();
        } catch (Exception e) {
            throw new RenditionException(format("Error rendering %s to %s", RenditionMimeTypes.APPLICATION_OPEN_XML_WORD,
                RenditionMimeTypes.IMAGE_JPG), e);
        }
    }
}
