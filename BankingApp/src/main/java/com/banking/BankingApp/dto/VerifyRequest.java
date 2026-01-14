package com.banking.BankingApp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyRequest {
    @NotBlank @Email private String email;
    @NotBlank private String verificationCode;
}