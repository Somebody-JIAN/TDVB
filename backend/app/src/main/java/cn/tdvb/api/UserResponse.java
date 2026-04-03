package cn.tdvb.api;

import cn.tdvb.entity.UserRole;

public record UserResponse(Long id, String username, String email, String resourceID, UserRole role) {
}
