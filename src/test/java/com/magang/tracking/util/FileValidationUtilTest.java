package com.magang.tracking.util;

import com.magang.tracking.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class FileValidationUtilTest {

    @Test
    void validateDocument_lolosUntukPdfValid() {
        MockMultipartFile file = new MockMultipartFile(
            "dokumen", "surat.pdf", "application/pdf", "isi dummy".getBytes()
        );
        assertDoesNotThrow(() -> FileValidationUtil.validateDocument(file));
    }

    @Test
    void validateDocument_tolakEkstensiTidakDiizinkan() {
        MockMultipartFile file = new MockMultipartFile(
            "dokumen", "script.exe", "application/octet-stream", "isi dummy".getBytes()
        );
        assertThrows(BadRequestException.class, () -> FileValidationUtil.validateDocument(file));
    }

    @Test
    void validateDocument_tolakContentTypePalsu() {
        // Ekstensi .pdf tapi content-type bukan pdf (indikasi file dipalsukan)
        MockMultipartFile file = new MockMultipartFile(
            "dokumen", "surat.pdf", "application/x-msdownload", "isi dummy".getBytes()
        );
        assertThrows(BadRequestException.class, () -> FileValidationUtil.validateDocument(file));
    }

    @Test
    void validateDocument_tolakUkuranMelebihiBatas() {
        byte[] bigContent = new byte[6 * 1024 * 1024]; // 6MB > batas 5MB
        MockMultipartFile file = new MockMultipartFile(
            "dokumen", "besar.pdf", "application/pdf", bigContent
        );
        assertThrows(BadRequestException.class, () -> FileValidationUtil.validateDocument(file));
    }

    @Test
    void validateDocument_bolehKosongKarenaOpsional() {
        MockMultipartFile emptyFile = new MockMultipartFile(
            "dokumen", "", "application/pdf", new byte[0]
        );
        assertDoesNotThrow(() -> FileValidationUtil.validateDocument(emptyFile));
    }

    @Test
    void validateImage_lolosUntukJpgValid() {
        MockMultipartFile file = new MockMultipartFile(
            "dokumentasi", "foto.jpg", "image/jpeg", "isi dummy".getBytes()
        );
        assertDoesNotThrow(() -> FileValidationUtil.validateImage(file));
    }

    @Test
    void validateImage_tolakPdfUntukFieldGambar() {
        MockMultipartFile file = new MockMultipartFile(
            "dokumentasi", "dokumen.pdf", "application/pdf", "isi dummy".getBytes()
        );
        assertThrows(BadRequestException.class, () -> FileValidationUtil.validateImage(file));
    }

    @Test
    void buildSafeFileName_membuangKarakterPathTraversal() {
        MockMultipartFile file = new MockMultipartFile(
            "dokumen", "../../etc/passwd.pdf", "application/pdf", "isi dummy".getBytes()
        );
        String safeName = FileValidationUtil.buildSafeFileName(file);
        assertFalse(safeName.contains("/"));
        assertFalse(safeName.contains(".."));
        assertTrue(safeName.endsWith("passwd.pdf"));
    }
}