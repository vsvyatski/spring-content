package internal.org.springframework.content.docx4j;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.docx4j.Docx4J;
import org.docx4j.model.fields.FieldUpdater;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.springframework.content.commons.io.FileRemover;
import org.springframework.content.commons.io.ObservableInputStream;
import org.springframework.content.commons.renditions.RenditionProvider;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;

import static java.lang.String.format;

@Service
public class WordToPdfRenditionProvider implements RenditionProvider {

    private static final Log logger = LogFactory.getLog(WordToPdfRenditionProvider.class);

    @Override
    public String consumes() {
        return Docx4jMimeTypes.APPLICATION_OPEN_XML_WORD;
    }

    @Override
    public String[] produces() {
        return new String[] { Docx4jMimeTypes.APPLICATION_PDF };
    }

    @Override
    public InputStream convert(InputStream fromInputSource, String toMimeType) {
        try {
            WordprocessingMLPackage pkg = WordprocessingMLPackage.load(fromInputSource);

            FieldUpdater updater = new FieldUpdater(pkg);
            updater.update(true);

            File tmpFile = Files.createTempFile(null, null).toFile();
            OutputStream os = new java.io.FileOutputStream(tmpFile);

            Docx4J.toPDF(pkg, os);
            os.close();

            if (pkg.getMainDocumentPart().getFontTablePart() != null) {
                pkg.getMainDocumentPart().getFontTablePart().deleteEmbeddedFontTempFiles();
            }

            return new ObservableInputStream(new FileInputStream(tmpFile), new FileRemover(tmpFile));
        } catch (Exception e) {
            logger.warn(format("%s rendition failed", toMimeType), e);
        }

        return null;
    }
}
