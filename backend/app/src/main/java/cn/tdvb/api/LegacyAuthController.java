package cn.tdvb.api;

import cn.tdvb.security.JwtService;
import cn.tdvb.security.RsaCryptoService;
import cn.tdvb.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LegacyAuthController {

    private final UserService userService;
    private final JwtService jwtService;
    private final RsaCryptoService rsaCryptoService;

    public LegacyAuthController(UserService userService, JwtService jwtService, RsaCryptoService rsaCryptoService) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.rsaCryptoService = rsaCryptoService;
    }

    @PostMapping("/login")
    public LoginResponse legacyLogin(@RequestBody @Valid LoginRequest request) {
        String rawPassword = resolveRawPassword(request.encryptedPassword(), request.password());
        UserResponse user = userService.login(request.username(), rawPassword);
        String token = jwtService.generateToken(user.id(), user.username(), user.role());
        return new LoginResponse(token, user);
    }

    private String resolveRawPassword(String encryptedPassword, String password) {
        if (StringUtils.hasText(encryptedPassword)) {
            String raw = rsaCryptoService.decryptOrRaw(encryptedPassword);
            if (StringUtils.hasText(raw)) {
                return raw;
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid encrypted password");
        }
        if (StringUtils.hasText(password)) {
            return password;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
    }
}
