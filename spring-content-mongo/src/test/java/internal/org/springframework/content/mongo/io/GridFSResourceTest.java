package internal.org.springframework.content.mongo.io;

import com.mongodb.client.gridfs.model.GridFSFile;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class GridFSResourceTest {

    private GridFsStoreResource r;

    private String location;
    private GridFsTemplate gridfs;

    private GridFSFile file;

    @BeforeEach
    void createTemplate() {
        location = "some-location";
        gridfs = mock(GridFsTemplate.class);
        r = new GridFsStoreResource(location, gridfs);
    }

    @Nested
    class Resource {

        @Test
        void isOpenShouldReturnFalse() {
            assertThat(r.isOpen()).isFalse();
        }

        @Test
        void getDescriptionShouldReturnSomething() {
            assertThat(r.getDescription()).isNotNull();
        }

        @Nested
        class IsReadable {
            @Nested
            @DisplayName("Given the file exists")
            class FileExists {
                @BeforeEach
                void fileExists() {
                    when(gridfs.findOne(any())).thenReturn(mock(GridFSFile.class));
                }

                @Test
                void shouldReturnTrue() {
                    assertThat(r.isReadable()).isTrue();
                }
            }

            @Nested
            @DisplayName("Given the file doesn't exist")
            class FileDoesntExist {
                @Test
                void shouldReturnFalse() {
                    assertThat(r.isReadable()).isFalse();
                }
            }
        }

        @Nested
        class ContentLength {
            @BeforeEach
            void mockFile() {
                file = mock(GridFSFile.class);
            }

            @Nested
            @DisplayName("Given the file exists")
            class FileExists {
                @BeforeEach
                void fileExists() {
                    when(gridfs.findOne(any())).thenReturn(file);
                }

                @Test
                void shouldReturnFilesLength() throws Exception {
                    r.contentLength();
                    verify(file).getLength();
                }
            }

            @Nested
            @DisplayName("Given the file doesn't exist")
            class FileDoesntExist {
                @Test
                void shouldThrowFileNotFoundException() {
                    assertThatThrownBy(() -> r.contentLength())
                        .isInstanceOf(FileNotFoundException.class)
                        .hasMessage(String.format("GridFS resource not found [location = '%s']", location));
                    verify(file, never()).getLength();
                }
            }
        }

        @Nested
        class GetFilename {
            @Test
            void shouldReturnLocation() {
                assertThat(r.getFilename()).isEqualTo("some-location");
            }
        }

        @Nested
        class GetId {
            @BeforeEach
            void mockFile() {
                file = mock(GridFSFile.class);
            }

            @Nested
            @DisplayName("Given the file exists")
            class FileExists {
                @BeforeEach
                void fileExists() {
                    when(gridfs.findOne(any())).thenReturn(file);
                }

                @Test
                void shouldReturnFilesId() throws Exception {
                    r.getId();
                    verify(file).getId();
                }
            }

            @Nested
            @DisplayName("Given the file doesn't exist")
            class FileDoesntExist {
                @Test
                void shouldThrowFileNotFoundException() {
                    assertThatThrownBy(() -> r.getId())
                        .isInstanceOf(FileNotFoundException.class)
                        .hasMessage(String.format("GridFS resource not found [location = '%s']", location));
                    verify(file, never()).getId();
                }
            }
        }

        @Nested
        class Exists {
            @Nested
            @DisplayName("Given the file exists")
            class FileExists {
                @BeforeEach
                void fileExists() {
                    file = mock(GridFSFile.class);
                    when(gridfs.findOne(any())).thenReturn(file);
                }

                @Test
                void shouldReturnTrue() {
                    assertThat(r.exists()).isTrue();
                }
            }

            @Nested
            @DisplayName("Given the file doesn't exist")
            class FileDoesntExist {
                @Test
                void shouldReturnFalse() {
                    assertThat(r.exists()).isFalse();
                }
            }
        }

        @Nested
        class GetInputStream {
            @Nested
            @DisplayName("Given the file exists")
            class FileExists {
                @BeforeEach
                void fileExists() {
                    file = mock(GridFSFile.class);
                    when(gridfs.findOne(any())).thenReturn(file);
                    when(gridfs.getResource(location)).thenReturn(mock(GridFsResource.class));
                }

                @Test
                void shouldReturnFilesInputStream() throws Exception {
                    r.getInputStream();
                    verify(gridfs).getResource(location);
                }
            }

            @Nested
            @DisplayName("Given the file doesn't exist")
            class FileDoesntExist {
                @Test
                void shouldThrowFileNotFoundException() {
                    assertThatThrownBy(() -> r.getInputStream())
                        .isInstanceOf(FileNotFoundException.class)
                        .hasMessage(String.format("GridFS resource not found [location = '%s']", location));
                    verify(gridfs, never()).getResource(location);
                }
            }
        }

        @Nested
        class LastModified {
            @BeforeEach
            void mockFile() {
                file = mock(GridFSFile.class);
            }

            @Nested
            @DisplayName("Given the file exists")
            class FileExists {
                @BeforeEach
                void fileExists() {
                    when(gridfs.findOne(any())).thenReturn(file);
                    when(file.getUploadDate()).thenReturn(new Date());
                }

                @Test
                void shouldReturnFilesUploadDate() throws Exception {
                    r.lastModified();
                    verify(file).getUploadDate();
                }
            }

            @Nested
            @DisplayName("Given the file doesn't exist")
            class FileDoesntExist {
                @Test
                void shouldThrowFileNotFoundException() {
                    assertThatThrownBy(() -> r.lastModified())
                        .isInstanceOf(FileNotFoundException.class)
                        .hasMessage(String.format("GridFS resource not found [location = '%s']", location));
                    verify(file, never()).getUploadDate();
                }
            }
        }
    }

    @Nested
    class WritableResource {
        @Nested
        class IsWritable {
            @Nested
            @DisplayName("Given the file exists")
            class FileExists {
                @BeforeEach
                void fileExists() {
                    when(gridfs.findOne(any())).thenReturn(mock(GridFSFile.class));
                }

                @Test
                void shouldReturnTrue() {
                    assertThat(r.isWritable()).isTrue();
                }
            }

            @Nested
            @DisplayName("Given the file doesn't exist")
            class FileDoesntExist {
                @Test
                void shouldReturnTrueBecauseOutputStreamCanCreate() {
                    assertThat(r.isWritable()).isTrue();
                }
            }
        }

        @Nested
        class GetOutputStream {
            @Test
            void shouldStoreContentAndDeleteExistingContent() throws Exception {
                OutputStream out = r.getOutputStream();
                out.write(new byte[]{32}, 0, 1);
                IOUtils.closeQuietly(out);

                verify(gridfs).store(any(InputStream.class), eq(location));
                verify(gridfs).delete(any());
            }
        }
    }

    @Nested
    class DeletableResource {
        @Nested
        class Delete {
            @Nested
            @DisplayName("Given the file exists")
            class FileExists {
                @BeforeEach
                void fileExists() {
                    file = mock(GridFSFile.class);
                    when(gridfs.findOne(any())).thenReturn(file);
                }

                @Test
                void shouldDeleteFile() {
                    r.delete();
                    verify(gridfs).delete(any());
                }
            }

            @Nested
            @DisplayName("Given the file doesn't exist")
            class FileDoesntExist {
                @Test
                void shouldDeleteByFilenameQuery() {
                    r.delete();
                    verify(gridfs).delete(any());
                }
            }
        }
    }
}
