package com.magang.tracking.security.jwt;

import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Menyimpan token yang sudah di-logout (blacklist) supaya tidak bisa dipakai lagi
 * walau masa berlakunya (24 jam) belum habis.
 *
 * Catatan: implementasi in-memory ini cukup untuk skala single-instance/skripsi.
 * Untuk production multi-instance, ganti dengan Redis/DB agar konsisten antar server.
 */
@Component
public class TokenBlacklistService {

    // token -> waktu expired token tsb (dipakai untuk auto-cleanup)
    private final Map<String, Date> blacklist = new ConcurrentHashMap<>();

    public void blacklist(String token, Date expiryDate) {
        blacklist.put(token, expiryDate);
        cleanupExpired();
    }

    public boolean isBlacklisted(String token) {
        return blacklist.containsKey(token);
    }

    private void cleanupExpired() {
        Date now = new Date();
        blacklist.entrySet().removeIf(entry -> entry.getValue().before(now));
    }
}