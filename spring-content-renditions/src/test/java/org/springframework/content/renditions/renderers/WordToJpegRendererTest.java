package org.springframework.content.renditions.renderers;

import org.apache.poi.ooxml.POIXMLException;
import org.apache.poi.ooxml.POIXMLProperties;
import org.apache.poi.openxml4j.exceptions.NotOfficeXmlFileException;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.content.commons.renditions.RenditionProvider;
import org.springframework.content.renditions.RenditionException;
import org.springframework.content.renditions.RenditionMimeTypes;
import org.springframework.renditions.poi.POIService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class WordToJpegRendererTest {

    private final String toMimeType = RenditionMimeTypes.IMAGE_JPEG;
    POIXMLProperties props;
    private POIService poi;
    private XWPFDocument doc;
    private RenditionProvider renderer;
    private InputStream input;
    private Exception e;

    @Nested
    class WordToJpegRendererCases {
        @Nested
        class Consumes {
            @BeforeEach
            void setUp() {
                poi = mock(POIService.class);
                renderer = new WordToJpegRenderer(poi);
            }

            @Test
            void shouldReturnWordMlMimeType() {
                assertThat(renderer.consumes()).isEqualTo(RenditionMimeTypes.APPLICATION_OPEN_XML_WORD);
            }
        }

        @Nested
        class Produces {
            @BeforeEach
            void setUp() {
                poi = mock(POIService.class);
                renderer = new WordToJpegRenderer(poi);
            }

            @Test
            void shouldReturnJpegMimeType() {
                assertThat(renderer.produces()).contains(RenditionMimeTypes.IMAGE_JPG);
            }
        }

        @Nested
        class Convert {
            @Nested
            @DisplayName("Given an input stream and a MIME type")
            class InputStreamAndMimeType {
                @BeforeEach
                void setUp() throws IOException {
                    poi = mock(POIService.class);
                    renderer = new WordToJpegRenderer(poi);

                    doc = mock(XWPFDocument.class);
                    when(poi.xwpfDocument(any())).thenReturn(doc);
                    props = mock(POIXMLProperties.class);
                    when(doc.getProperties()).thenReturn(props);

                    input = new ByteArrayInputStream("".getBytes());

                    try {
                        renderer.convert(input, toMimeType);
                    } catch (Exception e) {
                        WordToJpegRendererTest.this.e = e;
                    }
                }

                @Test
                void shouldGetEmbeddedThumbnailFromXWPFDocumentProperties() throws IOException {
                    verify(props).getThumbnailImage();
                }

                @Nested
                @DisplayName("When the input stream is not a valid Word file")
                class InputStreamIsNotValidWordFile {
                    @BeforeEach
                    void setUp() throws IOException {
                        poi = mock(POIService.class);
                        renderer = new WordToJpegRenderer(poi);

                        doc = mock(XWPFDocument.class);
                        when(poi.xwpfDocument(any())).thenReturn(doc);
                        props = mock(POIXMLProperties.class);
                        when(doc.getProperties()).thenReturn(props);

                        input = new ByteArrayInputStream("".getBytes());

                        doc = mock(XWPFDocument.class);
                        doThrow(NotOfficeXmlFileException.class).when(poi)
                            .xwpfDocument(any());

                        try {
                            renderer.convert(input, toMimeType);
                        } catch (Exception e) {
                            WordToJpegRendererTest.this.e = e;
                        }
                    }

                    @Test
                    void shouldThrowRenditionException() {
                        assertThat(e).isNotNull();
                        assertThat(e).isInstanceOf(RenditionException.class);
                    }
                }

                @Nested
                @DisplayName("When the Word document fails to return properties")
                class WordDocumentFailsToReturnProperties {
                    @BeforeEach
                    void setUp() throws IOException {
                        poi = mock(POIService.class);
                        renderer = new WordToJpegRenderer(poi);

                        doc = mock(XWPFDocument.class);
                        when(poi.xwpfDocument(any())).thenReturn(doc);
                        props = mock(POIXMLProperties.class);
                        when(doc.getProperties()).thenReturn(props);

                        input = new ByteArrayInputStream("".getBytes());

                        doc = mock(XWPFDocument.class);
                        when(poi.xwpfDocument(any())).thenReturn(doc);
                        props = mock(POIXMLProperties.class);
                        doThrow(POIXMLException.class).when(doc).getProperties();

                        try {
                            renderer.convert(input, toMimeType);
                        } catch (Exception e) {
                            WordToJpegRendererTest.this.e = e;
                        }
                    }

                    @Test
                    void shouldThrowRenditionException() {
                        assertThat(e).isNotNull();
                        assertThat(e).isInstanceOf(RenditionException.class);
                    }
                }

                @Nested
                @DisplayName("When the Word document fails to return a thumbnail")
                class WordDocumentFailsToReturnThumbnail {
                    @BeforeEach
                    void setUp() throws IOException {
                        poi = mock(POIService.class);
                        renderer = new WordToJpegRenderer(poi);

                        doc = mock(XWPFDocument.class);
                        when(poi.xwpfDocument(any())).thenReturn(doc);
                        props = mock(POIXMLProperties.class);
                        when(doc.getProperties()).thenReturn(props);

                        input = new ByteArrayInputStream("".getBytes());

                        doc = mock(XWPFDocument.class);
                        when(poi.xwpfDocument(any())).thenReturn(doc);
                        props = mock(POIXMLProperties.class);
                        when(doc.getProperties()).thenReturn(props);
                        doThrow(IOException.class).when(props).getThumbnailImage();

                        try {
                            renderer.convert(input, toMimeType);
                        } catch (Exception e) {
                            WordToJpegRendererTest.this.e = e;
                        }
                    }

                    @Test
                    void shouldThrowRenditionException() {
                        assertThat(e).isNotNull();
                        assertThat(e).isInstanceOf(RenditionException.class);
                    }
                }
            }

            @Nested
            @DisplayName("Given a null input stream")
            class NullInputStream {
                @BeforeEach
                void setUp() {
                    poi = mock(POIService.class);
                    renderer = new WordToJpegRenderer(poi);

                    try {
                        renderer.convert(input, toMimeType);
                    } catch (Exception e) {
                        WordToJpegRendererTest.this.e = e;
                    }
                }

                @Test
                void shouldGetEmbeddedThumbnailFromXWPFDocumentProperties() {
                    assertThat(e).isNotNull();
                }
            }
        }
    }
}
