package cn.tdvb.api;

import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
    String encryptedOldPassword,
    @Size(min = 6, max = 64) String oldPassword,
    String encryptedNewPassword,
    @Size(min = 6, max = 64) String newPassword
) {
}
