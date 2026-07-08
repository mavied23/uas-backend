package com.magang.tracking.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MahasiswaBimbinganResponse {
    private Long mahasiswaId;
    private String nim;
    private String nama;
    private String prodi;
    private String email;
    private String statusPenempatan;
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
}