package cn.tdvb.api;

public record LoginResponse(String accessToken, UserResponse user) {
}

