package com.magang.tracking.repository;

import com.magang.tracking.entity.PengajuanMagang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface PengajuanMagangRepository extends JpaRepository<PengajuanMagang, Long> {
    // Mencari pengajuan terakhir berdasarkan ID mahasiswa
    Optional<PengajuanMagang> findFirstByMahasiswaIdOrderByTanggalPengajuanDesc(Long mahasiswaId);

    long countByStatus(String status);

    // Satu query untuk hitung semua status sekaligus (dipakai dashboard stats)
    // Hasil: List<Object[]> -> [0] = status (String), [1] = jumlah (Long)
    @Query("SELECT p.status, COUNT(p) FROM PengajuanMagang p GROUP BY p.status")
    List<Object[]> countGroupByStatus();
}