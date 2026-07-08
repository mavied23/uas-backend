package com.magang.tracking.dto.request;

import lombok.Data;

@Data
public class CreateDosenRequest {
    private String username;
    private String password;
    private String nidn;
    private String nama;
    private String email;
}