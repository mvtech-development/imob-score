package com.imobscore.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateBrokerRequest(
        @NotBlank String name,
        @NotBlank String phone,
        @NotBlank String cpf,
        @NotBlank String city,
        @Email @NotBlank String email,
        @NotBlank String password
) {
}
