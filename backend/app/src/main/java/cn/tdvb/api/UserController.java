package cn.tdvb.api;

import cn.tdvb.security.AuthContextService;
import cn.tdvb.security.AuthenticatedUser;
import cn.tdvb.security.JwtService;
import cn.tdvb.security.RsaCryptoService;
import cn.tdvb.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthContextService authContextService;
    private final RsaCryptoService rsaCryptoService;

    public UserController(
        UserService userService,
        JwtService jwtService,
        AuthContextService authContextService,
        RsaCryptoService rsaCryptoService
    ) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.authContextService = authContextService;
        this.rsaCryptoService = rsaCryptoService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody @Valid RegisterUserRequest request) {
        String rawPassword = resolveRawPassword(request.encryptedPassword(), request.password());
        return userService.register(request.username(), rawPassword, request.email(), request.role());
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest request) {
        String rawPassword = resolveRawPassword(request.encryptedPassword(), request.password());
        UserResponse user = userService.login(request.username(), rawPassword);
        String token = jwtService.generateToken(user.id(), user.username(), user.role());
        return new LoginResponse(token, user);
    }

    @GetMapping("/me")
    public UserResponse me() {
        AuthenticatedUser currentUser = authContextService.requireCurrentUser();
        return userService.me(currentUser);
    }

    @PatchMapping("/{id}/role")
    public UserResponse updateRole(@PathVariable Long id, @RequestBody @Valid UpdateUserRoleRequest request) {
        AuthenticatedUser currentUser = authContextService.requireCurrentUser();
        return userService.updateUserRole(currentUser, id, request.role());
    }

    @PatchMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@RequestBody @Valid ChangePasswordRequest request) {
        AuthenticatedUser currentUser = authContextService.requireCurrentUser();
        String oldRawPassword = resolveRawPassword(request.encryptedOldPassword(), request.oldPassword(), "Old password");
        String newRawPassword = resolveRawPassword(request.encryptedNewPassword(), request.newPassword(), "New password");
        userService.changePassword(currentUser, oldRawPassword, newRawPassword);
    }

    private String resolveRawPassword(String encryptedPassword, String password) {
        return resolveRawPassword(encryptedPassword, password, "Password");
    }

    private String resolveRawPassword(String encryptedPassword, String password, String fieldName) {
        if (StringUtils.hasText(encryptedPassword)) {
            return decryptPassword(encryptedPassword);
        }
        if (StringUtils.hasText(password)) {
            return password;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
    }

    private String decryptPassword(String encryptedPassword) {
        String raw = rsaCryptoService.decryptOrRaw(encryptedPassword);
        if (!StringUtils.hasText(raw)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid encrypted password");
        }
        return raw;
    }
}
