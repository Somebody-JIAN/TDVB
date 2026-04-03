package cn.tdvb.config;

import cn.tdvb.entity.SystemUser;
import cn.tdvb.entity.UserRole;
import cn.tdvb.entity.UserPermission;
import cn.tdvb.repository.UserPermissionRepository;
import cn.tdvb.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminUserInitializer implements ApplicationRunner {

    private static final String ADMIN_RESOURCE_ID = "admin_user";
    private static final String ADMIN_EMAIL = "admin@tdvb.local";
    private static final String PERMISSION_PREFIX = "permission_";

    private final UserRepository userRepository;
    private final UserPermissionRepository userPermissionRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserInitializer(
        UserRepository userRepository,
        UserPermissionRepository userPermissionRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userPermissionRepository = userPermissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensurePermissions();

        UserPermission adminPermission = userPermissionRepository.findByName(UserRole.ADMIN.name())
            .orElseThrow();
        SystemUser admin = userRepository.findByResourceID(ADMIN_RESOURCE_ID)
            .orElseGet(() -> userRepository.findByEmail(ADMIN_EMAIL).orElseGet(SystemUser::new));

        boolean isNew = admin.getId() == null;
        admin.setResourceID(ADMIN_RESOURCE_ID);
        admin.setUsername("admin");
        admin.setEmail(ADMIN_EMAIL);
        admin.setPasswordHash(passwordEncoder.encode("tdvbsystem"));
        admin.setPermission(adminPermission);
        admin.setUpdateUser(ADMIN_RESOURCE_ID);
        if (isNew) {
            admin.setCreateUser(ADMIN_RESOURCE_ID);
        }
        userRepository.save(admin);
    }

    private void ensurePermissions() {
        for (UserRole role : UserRole.values()) {
            if (userPermissionRepository.existsByName(role.name())) {
                continue;
            }
            UserPermission permission = new UserPermission();
            permission.setName(role.name());
            permission.setResourceID(PERMISSION_PREFIX + role.name().toLowerCase());
            permission.setCreateUser(ADMIN_RESOURCE_ID);
            permission.setUpdateUser(ADMIN_RESOURCE_ID);
            userPermissionRepository.save(permission);
        }
    }
}
