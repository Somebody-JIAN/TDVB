package cn.tdvb.security;

import cn.tdvb.entity.UserRole;

public record AuthenticatedUser(Long id, String username, UserRole role) {
}
