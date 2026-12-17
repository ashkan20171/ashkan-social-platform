package com.ashkan.social;

import com.ashkan.social.service.MediaStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.file.Path;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MediaStorageServiceTest {
    @TempDir Path temp;

    @Test
    void storesPngWithGeneratedName() {
        byte[] pngHeader = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 0};
        MediaStorageService storage = new MediaStorageService(temp.toString());
        String url = storage.store(new MockMultipartFile("file", "photo.png", "image/png", pngHeader));
        assertThat(url).matches("/uploads/[a-f0-9-]{36}\\.png");
        assertThat(temp.resolve(url.substring("/uploads/".length()))).exists();
    }

    @Test
    void storesPdfAttachmentWithGeneratedName() {
        byte[] pdfHeader = "%PDF-1.7\nAshkan".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        MediaStorageService storage = new MediaStorageService(temp.toString());
        String url = storage.store(new MockMultipartFile("file", "brief.pdf", "application/pdf", pdfHeader));
        assertThat(url).matches("/uploads/[a-f0-9-]{36}\\.pdf");
        assertThat(temp.resolve(url.substring("/uploads/".length()))).exists();
    }

    @Test
    void rejectsSpoofedMimeType() {
        MediaStorageService storage = new MediaStorageService(temp.toString());
        MockMultipartFile fake = new MockMultipartFile("file", "photo.png", "image/png", "not an image".getBytes());
        assertThatThrownBy(() -> storage.store(fake)).isInstanceOf(IllegalArgumentException.class);
    }
}
