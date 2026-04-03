package cn.tdvb.repository;

import cn.tdvb.entity.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserPermissionRepository extends JpaRepository<UserPermission, Long> {

    Optional<UserPermission> findByName(String name);

    boolean existsByName(String name);
}

