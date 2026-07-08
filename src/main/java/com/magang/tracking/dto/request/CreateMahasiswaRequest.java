package com.magang.tracking.dto.request;

import lombok.Data;

@Data
public class CreateMahasiswaRequest {
    private String username;
    private String password;
    private String nim;
    private String nama;
    private String prodi;
    private String email;
}