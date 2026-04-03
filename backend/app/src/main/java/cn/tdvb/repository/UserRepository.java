package cn.tdvb.repository;

import cn.tdvb.entity.SystemUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<SystemUser, Long> {

    Optional<SystemUser> findByUsername(String username);

    Optional<SystemUser> findByResourceID(String resourceID);

    boolean existsByResourceID(String resourceID);

    Optional<SystemUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
