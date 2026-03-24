package cn.tdvb.service;

import cn.tdvb.api.UserResponse;
import cn.tdvb.entity.UserEntity;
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
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(String username, String rawPassword) {
        String normalizedUsername = username.trim().toLowerCase();
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        UserEntity user = new UserEntity();
        user.setUsername(normalizedUsername);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        UserEntity saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getUsername());
    }

    @Transactional(readOnly = true)
    public UserResponse login(String username, String rawPassword) {
        String normalizedUsername = username.trim().toLowerCase();
        UserEntity user = userRepository.findByUsername(normalizedUsername)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password"));
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        return new UserResponse(user.getId(), user.getUsername());
    }

    @Transactional(readOnly = true)
    public UserResponse me(AuthenticatedUser authenticatedUser) {
        UserEntity user = userRepository.findById(authenticatedUser.id())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        return new UserResponse(user.getId(), user.getUsername());
    }
}
