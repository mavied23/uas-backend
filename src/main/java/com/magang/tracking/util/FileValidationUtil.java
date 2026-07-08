package com.magang.tracking.util;

import com.magang.tracking.exception.BadRequestException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

public final class FileValidationUtil {

    private FileValidationUtil() {}

    private static final long MAX_DOCUMENT_SIZE = 5L * 1024 * 1024; // 5MB
    private static final long MAX_IMAGE_SIZE = 3L * 1024 * 1024; // 3MB

    private static final Set<String> DOCUMENT_EXTENSIONS = Set.of("pdf", "doc", "docx");
    private static final Set<String> IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png");

    private static final Set<String> DOCUMENT_CONTENT_TYPES = Set.of(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private static final Set<String> IMAGE_CONTENT_TYPES = Set.of(
        "image/jpeg", "image/png"
    );

    /**
     * Validasi file dokumen (PDF/DOC/DOCX), dipakai untuk dokumen pengajuan magang & laporan akhir.
     */
    public static void validateDocument(MultipartFile file) {
        validate(file, DOCUMENT_EXTENSIONS, DOCUMENT_CONTENT_TYPES, MAX_DOCUMENT_SIZE, "dokumen (PDF/DOC/DOCX)");
    }

    /**
     * Validasi file gambar (JPG/PNG), dipakai untuk dokumentasi logbook.
     */
    public static void validateImage(MultipartFile file) {
        validate(file, IMAGE_EXTENSIONS, IMAGE_CONTENT_TYPES, MAX_IMAGE_SIZE, "gambar (JPG/PNG)");
    }

    private static void validate(
        MultipartFile file,
        Set<String> allowedExtensions,
        Set<String> allowedContentTypes,
        long maxSize,
        String labelForError
    ) {
        if (file == null || file.isEmpty()) {
            return; // optional file, biar caller yang tentukan wajib/tidak
        }

        if (file.getSize() > maxSize) {
            throw new BadRequestException(
                "Ukuran file terlalu besar. Maksimal " + (maxSize / (1024 * 1024)) + "MB."
            );
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            throw new BadRequestException("Nama file tidak valid.");
        }

        String extension = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase();
        if (!allowedExtensions.contains(extension)) {
            throw new BadRequestException(
                "Tipe file tidak diizinkan. Harap upload file " + labelForError + "."
            );
        }

        String contentType = file.getContentType();
        if (contentType == null || !allowedContentTypes.contains(contentType.toLowerCase())) {
            throw new BadRequestException(
                "Tipe file tidak dikenali/tidak diizinkan. Harap upload file " + labelForError + "."
            );
        }
    }

    /**
     * Sanitasi nama file untuk mencegah path traversal (../, karakter aneh, dsb)
     * sekaligus memastikan nama file tetap unik.
     */
    public static String buildSafeFileName(MultipartFile file) {
        String original = file.getOriginalFilename();
        if (original == null) {
            original = "file";
        }
        // Ambil nama file saja (buang path), lalu buang karakter selain huruf/angka/titik/underscore/strip
        String baseName = original.replaceAll("^.*[\\\\/]", "");
        baseName = baseName.replaceAll("[^a-zA-Z0-9._-]", "_");
        return System.currentTimeMillis() + "_" + baseName;
    }
}