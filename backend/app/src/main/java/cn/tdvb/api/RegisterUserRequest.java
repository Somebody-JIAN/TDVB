package cn.tdvb.api;

import cn.tdvb.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
    @NotBlank @Size(min = 3, max = 64) String username,
    String encryptedPassword,
    @Size(min = 6, max = 64) String password,
    @NotBlank @Size(max = 128) String email,
    UserRole role
) {
}
