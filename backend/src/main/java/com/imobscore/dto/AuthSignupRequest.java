package com.imobscore.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthSignupRequest(
        @NotBlank String name,
        @NotBlank String phone,
        @NotBlank String city,
        String agencyName,
        Long agencyId,
        @NotBlank String accountType,
        String cpf,
        String cnpj,
        String cep,
        String street,
        String neighborhood,
        String addressNumber,
        String addressComplement,
        @Email @NotBlank String email,
        @NotBlank String password
) {
}
