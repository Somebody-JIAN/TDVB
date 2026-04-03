package cn.tdvb.service;

import cn.tdvb.api.UserResponse;
import cn.tdvb.entity.UserRole;
import cn.tdvb.entity.SystemUser;
import cn.tdvb.entity.UserPermission;
import cn.tdvb.repository.UserPermissionRepository;
import cn.tdvb.repository.UserRepository;
import cn.tdvb.security.AuthenticatedUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserPermissionRepository userPermissionRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
        UserRepository userRepository,
        UserPermissionRepository userPermissionRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userPermissionRepository = userPermissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(String username, String rawPassword, String email, UserRole role) {
        String normalizedUsername = username.trim().toLowerCase();
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        SystemUser user = new SystemUser();
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setPermission(resolvePermission(role == null ? UserRole.NORMAL : role));
        SystemUser saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserResponse login(String loginIdentity, String rawPassword) {
        String identity = loginIdentity.trim().toLowerCase();

        // admin 用户允许通过用户名登录
        if ("admin".equals(identity)) {
            SystemUser admin = userRepository.findByResourceID("admin_user")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
            if (!passwordEncoder.matches(rawPassword, admin.getPasswordHash())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
            }
            return toResponse(admin);
        }

        // 其他用户仅允许通过 email 登录
        SystemUser user = userRepository.findByEmail(identity)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return toResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse me(AuthenticatedUser authenticatedUser) {
        SystemUser user = userRepository.findById(authenticatedUser.id())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        return toResponse(user);
    }

    @Transactional
    public UserResponse updateUserRole(AuthenticatedUser operator, Long userId, UserRole role) {
        if (operator.role() != UserRole.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only ADMIN can change user role");
        }
        SystemUser user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setPermission(resolvePermission(role));
        SystemUser saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Transactional
    public void changePassword(AuthenticatedUser operator, String oldRawPassword, String newRawPassword) {
        SystemUser user = userRepository.findById(operator.id())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        if (!passwordEncoder.matches(oldRawPassword, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Old password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(newRawPassword));
        userRepository.save(user);
    }

    private UserResponse toResponse(SystemUser user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getResourceID(),
            UserRole.valueOf(user.getPermission().getName())
        );
    }

    private UserPermission resolvePermission(UserRole role) {
        return userPermissionRepository.findByName(role.name())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Permission not initialized: " + role.name()
            ));
    }
}
