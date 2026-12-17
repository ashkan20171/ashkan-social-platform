package com.ashkan.social.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class MediaStorageService {
    private static final long MAX_BYTES = 25L * 1024 * 1024;
    private static final Map<String, String> ALLOWED = Map.ofEntries(
            Map.entry("image/jpeg", ".jpg"), Map.entry("image/png", ".png"),
            Map.entry("image/webp", ".webp"), Map.entry("image/gif", ".gif"),
            Map.entry("video/mp4", ".mp4"), Map.entry("video/webm", ".webm"),
            Map.entry("audio/webm", ".webm"), Map.entry("audio/ogg", ".ogg"),
            Map.entry("audio/mpeg", ".mp3"), Map.entry("audio/wav", ".wav"),
            Map.entry("audio/x-wav", ".wav"), Map.entry("application/pdf", ".pdf")
    );
    private final Path root;

    public MediaStorageService(@Value("${ashkan.media.location:./uploads}") String location) {
        this.root = Path.of(location).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Choose a file to upload");
        if (file.getSize() > MAX_BYTES) throw new IllegalArgumentException("File must be 25 MB or smaller");
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT).split(";", 2)[0].trim();
        String extension = ALLOWED.get(contentType);
        if (extension == null) throw new IllegalArgumentException("Only supported image, video, audio and PDF files are allowed");
        try {
            Files.createDirectories(root);
            byte[] content = file.getBytes();
            if (!matchesSignature(content, contentType))
                throw new IllegalArgumentException("The file content does not match its declared media type");
            String filename = UUID.randomUUID() + extension;
            Path destination = root.resolve(filename).normalize();
            if (!destination.startsWith(root)) throw new IllegalArgumentException("Invalid file name");
            Files.write(destination, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            return "/uploads/" + filename;
        } catch (IOException e) {
            throw new IllegalStateException("Could not store uploaded file", e);
        }
    }

    private boolean matchesSignature(byte[] b, String type) {
        if (b.length < 12) return false;
        return switch (type) {
            case "image/jpeg" -> (b[0] & 0xff) == 0xff && (b[1] & 0xff) == 0xd8 && (b[2] & 0xff) == 0xff;
            case "image/png" -> (b[0] & 0xff) == 0x89 && b[1] == 0x50 && b[2] == 0x4e && b[3] == 0x47;
            case "image/gif" -> b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8';
            case "image/webp" -> b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
            case "video/mp4" -> b[4] == 'f' && b[5] == 't' && b[6] == 'y' && b[7] == 'p';
            case "video/webm", "audio/webm" -> (b[0] & 0xff) == 0x1a && (b[1] & 0xff) == 0x45
                    && (b[2] & 0xff) == 0xdf && (b[3] & 0xff) == 0xa3;
            case "audio/ogg" -> b[0] == 'O' && b[1] == 'g' && b[2] == 'g' && b[3] == 'S';
            case "audio/mpeg" -> (b[0] == 'I' && b[1] == 'D' && b[2] == '3')
                    || ((b[0] & 0xff) == 0xff && (b[1] & 0xe0) == 0xe0);
            case "audio/wav", "audio/x-wav" -> b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'A' && b[10] == 'V' && b[11] == 'E';
            case "application/pdf" -> b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F' && b[4] == '-';
            default -> false;
        };
    }
}
