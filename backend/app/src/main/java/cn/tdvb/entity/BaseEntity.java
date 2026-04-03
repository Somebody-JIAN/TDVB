package cn.tdvb.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Instant createTime;

    @Column(nullable = false)
    private Instant updateTime;

    @Column(nullable = false, length = 64)
    private String createUser;

    @Column(nullable = false, length = 64)
    private String updateUser;

    @Column(nullable = false, unique = true, length = 64)
    private String resourceID;

    @PrePersist
    public void prePersistBase() {
        Instant now = Instant.now();
        if (this.createTime == null) {
            this.createTime = now;
        }
        if (this.updateTime == null) {
            this.updateTime = this.createTime;
        }
        if (isBlank(this.createUser)) {
            this.createUser = "system";
        }
        if (isBlank(this.updateUser)) {
            this.updateUser = this.createUser;
        }
        if (isBlank(this.resourceID)) {
            this.resourceID = generateResourceID();
        }
    }

    @PreUpdate
    public void preUpdateBase() {
        this.updateTime = Instant.now();
        if (isBlank(this.updateUser)) {
            this.updateUser = isBlank(this.createUser) ? "system" : this.createUser;
        }
    }

    public Long getId() {
        return id;
    }

    public Instant getCreateTime() {
        return createTime;
    }

    public Instant getUpdateTime() {
        return updateTime;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public String getResourceID() {
        return resourceID;
    }

    public void setResourceID(String resourceID) {
        this.resourceID = resourceID;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String generateResourceID() {
        long timestamp = System.currentTimeMillis();
        long random = ThreadLocalRandom.current().nextLong(10_000_000_000L);
        String randomPart = String.format("%010d", random);
        return "tdvb_" + timestamp + "_" + randomPart;
    }
}
