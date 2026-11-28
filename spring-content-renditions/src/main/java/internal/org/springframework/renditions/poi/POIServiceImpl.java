package internal.org.springframework.renditions.poi;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.renditions.poi.POIService;
import org.springframework.util.Assert;

import java.io.IOException;
import java.io.InputStream;

public class POIServiceImpl implements POIService {

    @Override
    public XWPFDocument xwpfDocument(InputStream stream) throws IOException {
        Assert.notNull(stream, "stream must not be null");
        return new XWPFDocument(stream);
    }
}
