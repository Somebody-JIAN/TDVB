package cn.tdvb.api;

import cn.tdvb.security.AuthContextService;
import cn.tdvb.security.AuthenticatedUser;
import cn.tdvb.security.JwtService;
import cn.tdvb.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;
    private final AuthContextService authContextService;

    public UserController(UserService userService, JwtService jwtService, AuthContextService authContextService) {
        this.userService = userService;
        this.jwtService = jwtService;
        this.authContextService = authContextService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody @Valid RegisterUserRequest request) {
        return userService.register(request.username(), request.password(), request.email(), request.role());
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest request) {
        UserResponse user = userService.login(request.username(), request.password());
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
}
