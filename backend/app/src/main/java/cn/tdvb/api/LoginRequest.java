package cn.tdvb.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank String username,
    String encryptedPassword,
    @Size(min = 6, max = 64) String password
) {
}
