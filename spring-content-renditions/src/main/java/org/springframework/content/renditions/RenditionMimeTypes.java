package org.springframework.content.renditions;

/**
 * MIME types used by rendition providers in this module.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
public final class RenditionMimeTypes {

    public static final String APPLICATION_PDF = "application/pdf";

    public static final String APPLICATION_OPEN_XML_WORD =
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    public static final String TEXT_PLAIN = "text/plain";

    public static final String IMAGE_JPEG = "image/jpeg";

    public static final String IMAGE_JPG = "image/jpg";

    public static final String IMAGE_PNG = "image/png";

    private RenditionMimeTypes() {
    }
}
