package internal.org.springframework.content.docx4j;

/**
 * MIME types used by DocX4j rendition providers.
 *
 * @author Vladimir Svyatski
 * @since 4.1.0
 */
public final class Docx4jMimeTypes {

    public static final String APPLICATION_OPEN_XML_WORD =
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    public static final String TEXT_PLAIN = "text/plain";

    public static final String TEXT_HTML = "text/html";

    public static final String APPLICATION_PDF = "application/pdf";

    private Docx4jMimeTypes() {
    }
}
