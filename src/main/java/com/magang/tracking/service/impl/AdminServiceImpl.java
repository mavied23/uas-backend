package com.magang.tracking.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.magang.tracking.dto.response.ApiResponse;
import com.magang.tracking.entity.Dosen;
import com.magang.tracking.entity.Logbook;
import com.magang.tracking.entity.Mahasiswa;
import com.magang.tracking.entity.PengajuanMagang;
import com.magang.tracking.entity.Penilaian;
import com.magang.tracking.exception.ResourceNotFoundException;
import com.magang.tracking.repository.DosenRepository;
import com.magang.tracking.repository.LogbookRepository;
import com.magang.tracking.repository.MahasiswaRepository;
import com.magang.tracking.repository.PengajuanMagangRepository;
import com.magang.tracking.repository.PenilaianRepository;
import com.magang.tracking.service.AdminService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final MahasiswaRepository mahasiswaRepository;
    private final DosenRepository dosenRepository;
    private final PengajuanMagangRepository pengajuanMagangRepository;
    private final LogbookRepository logbookRepository;
    private final PenilaianRepository penilaianRepository;
    private final com.magang.tracking.repository.UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Override
    public ApiResponse<?> getAllMahasiswa() {
        List<Mahasiswa> list = mahasiswaRepository.findAll();
        return new ApiResponse<>(true, "Daftar mahasiswa berhasil diambil.", list);
    }

    @Override
    public ApiResponse<?> getDetailMahasiswa(Long mahasiswaId) {
        Mahasiswa mahasiswa = mahasiswaRepository.findById(mahasiswaId)
                .orElseThrow(() -> new ResourceNotFoundException("Mahasiswa tidak ditemukan"));

        Map<String, Object> detail = new HashMap<>();
        detail.put("mahasiswa", mahasiswa);

        Optional<PengajuanMagang> pengajuan = pengajuanMagangRepository
                .findFirstByMahasiswaIdOrderByTanggalPengajuanDesc(mahasiswaId);
        detail.put("pengajuanTerakhir", pengajuan.orElse(null));

        List<Logbook> logbooks = logbookRepository.findByMahasiswaId(mahasiswaId);
        detail.put("logbook", logbooks);
        detail.put("jumlahLogbookDisetujui",
                logbookRepository.countByMahasiswaIdAndStatus(mahasiswaId, "DISETUJUI"));

        Optional<Penilaian> penilaian = penilaianRepository.findByMahasiswaId(mahasiswaId);
        detail.put("penilaian", penilaian.orElse(null));

        return new ApiResponse<>(true, "Detail mahasiswa berhasil diambil.", detail);
    }

    @Override
    public ApiResponse<?> getAllDosen() {
        List<Dosen> list = dosenRepository.findAll();
        return new ApiResponse<>(true, "Daftar dosen berhasil diambil.", list);
    }

    @Override
    public ApiResponse<?> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalMahasiswa", mahasiswaRepository.count());
        stats.put("totalDosen", dosenRepository.count());

        // Sebelumnya 4 query terpisah (countByStatus x4), sekarang 1 query GROUP BY
        Map<String, Long> countByStatus = new HashMap<>();
        for (Object[] row : pengajuanMagangRepository.countGroupByStatus()) {
            countByStatus.put((String) row[0], (Long) row[1]);
        }

        stats.put("pengajuanMenunggu", countByStatus.getOrDefault("MENUNGGU_VERIFIKASI", 0L));
        stats.put("pengajuanDiterima", countByStatus.getOrDefault("DITERIMA", 0L));
        stats.put("pengajuanRevisi", countByStatus.getOrDefault("REVISI", 0L));
        stats.put("pengajuanDitolak", countByStatus.getOrDefault("DITOLAK", 0L));

        return new ApiResponse<>(true, "Statistik dashboard berhasil diambil.", stats);
    }

    @Override
    public ApiResponse<?> createMahasiswa(com.magang.tracking.dto.request.CreateMahasiswaRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return new ApiResponse<>(false, "Username sudah digunakan.", null);
        }
        if (mahasiswaRepository.existsByNim(request.getNim())) {
            return new ApiResponse<>(false, "NIM sudah terdaftar.", null);
        }

        com.magang.tracking.entity.User user = new com.magang.tracking.entity.User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_MAHASISWA");
        user.setStatus("ACTIVE");
        user = userRepository.save(user);

        Mahasiswa mahasiswa = new Mahasiswa();
        mahasiswa.setNim(request.getNim());
        mahasiswa.setNama(request.getNama());
        mahasiswa.setProdi(request.getProdi());
        mahasiswa.setEmail(request.getEmail());
        mahasiswa.setUser(user);
        mahasiswaRepository.save(mahasiswa);

        return new ApiResponse<>(true, "Mahasiswa baru berhasil ditambahkan.", mahasiswa);
    }

    @Override
    public ApiResponse<?> createDosen(com.magang.tracking.dto.request.CreateDosenRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return new ApiResponse<>(false, "Username sudah digunakan.", null);
        }
        if (dosenRepository.existsByNidn(request.getNidn())) {
            return new ApiResponse<>(false, "NIDN sudah terdaftar.", null);
        }

        com.magang.tracking.entity.User user = new com.magang.tracking.entity.User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ROLE_DOSEN");
        user.setStatus("ACTIVE");
        user = userRepository.save(user);

        Dosen dosen = new Dosen();
        dosen.setNidn(request.getNidn());
        dosen.setNama(request.getNama());
        dosen.setEmail(request.getEmail());
        dosen.setUser(user);
        dosenRepository.save(dosen);

        return new ApiResponse<>(true, "Dosen baru berhasil ditambahkan.", dosen);
    }
}